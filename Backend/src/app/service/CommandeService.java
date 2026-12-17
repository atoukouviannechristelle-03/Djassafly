package app.service;

import app.dao.ArticleDAO;
import app.dao.CommandeDAO;
import app.dao.HistoriqueStatutDAO;
import app.dao.PaiementDAO;
import app.model.*;

import java.sql.SQLException;
import java.util.ArrayList;

public class CommandeService {

    // le calcul des frais est dans PanierService : on ne le réécrit pas
    private PanierService panier = new PanierService();

    // AJOUT : les DAO qui parlent a la base (avant, le service travaillait seulement en memoire)
    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final ArticleDAO articleDAO = new ArticleDAO();
    private final PaiementDAO paiementDAO = new PaiementDAO();
    private final HistoriqueStatutDAO historiqueDAO = new HistoriqueStatutDAO();

    // AJOUT (ecran 3 - Panier) : enregistre la commande ET chacun de ses articles en base
    public Commande enregistrer(Commande commande) {
        // securite : ne pas enregistrer deux fois la meme commande
        if (commande.getId() != 0) {
            throw new IllegalStateException("Cette commande est deja enregistree.");
        }
        try {
            commandeDAO.creer(commande);                 // remplit commande.id
            for (Article a : commande.getArticles()) {
                articleDAO.creer(commande.getId(), a);   // relie chaque article a la commande
            }
            return commande;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur de connexion a la base : " + e.getMessage());
        }
    }

    // MODIFIE (ecran 4 - Paiement) : en plus du calcul, tout est enregistre en base
    public Paiement payer(Commande commande, String methode) {

        // 1. on ne paie qu'une commande encore dans le panier
        if (commande.getStatut() != StatutCommande.PANIER) {
            throw new IllegalStateException("Cette commande est deja payee.");
        }

        // 2. on ne paie pas un panier vide
        if (commande.getArticles().isEmpty()) {
            throw new IllegalStateException("Le panier est vide.");
        }
        if (!methode.equals("WAVE") && !methode.equals("ORANGE_MONEY")
                && !methode.equals("MTN_MOMO") && !methode.equals("CARTE")) {
            throw new IllegalStateException("Methode de paiement non reconnue.");
        }

        // 3. le montant (articles + 10% + 500)
        int montant = panier.totalAPayer(commande);

        // 4. une reference unique
        String reference = "SIMU-" + System.currentTimeMillis();

        try {
            // AJOUT : si la commande n'est pas encore en base, on l'enregistre d'abord
            if (commande.getId() == 0) {
                enregistrer(commande);
            }

            // AJOUT : le paiement est ecrit dans la table paiement
            Paiement paiement = new Paiement(commande.getId(), montant, methode, reference);
            paiementDAO.creer(paiement);

            // AJOUT : le statut passe a PAYEE, est enregistre en base et trace dans l'historique
            StatutCommande ancien = commande.getStatut();
            commande.setStatut(StatutCommande.PAYEE);
            commandeDAO.mettreAJourStatut(commande);
            historiqueDAO.creer(commande.getId(), ancien, StatutCommande.PAYEE, "Paiement " + methode);

            return paiement;

        } catch (SQLException e) {
            throw new IllegalStateException("Erreur de connexion a la base : " + e.getMessage());
        }
    }

    // ==================== AJOUTS : SUIVI CLIENT (ecran 5) ====================

    // Renvoie les commandes du client, chacune avec ses articles
    public ArrayList<Commande> listerParClient(int idClient) {
        try {
            ArrayList<Commande> commandes = commandeDAO.trouverParClient(idClient);
            for (Commande c : commandes) {
                c.getArticles().addAll(articleDAO.trouverParCommande(c.getId()));
            }
            return commandes;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur de connexion a la base : " + e.getMessage());
        }
    }

    // Le paiement d'une commande (null si elle n'est pas encore payee)
    public Paiement trouverPaiement(int idCommande) {
        try {
            ArrayList<Paiement> paiements = paiementDAO.trouverParCommande(idCommande);
            if (paiements.isEmpty()) {
                return null;
            }
            return paiements.get(0);
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur de connexion a la base : " + e.getMessage());
        }
    }

    // ==================== AJOUTS : ADMIN (ecran 6) ====================

    // Toutes les commandes, avec le nom du client (pour la liste)
    public ArrayList<Commande> listerToutes() {
        try {
            return commandeDAO.trouverToutes();
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur de connexion a la base : " + e.getMessage());
        }
    }

    // Detail d'une commande : infos client + date + montant + statut + articles
    public Commande trouverParId(int idCommande) {
        try {
            Commande c = commandeDAO.trouverParId(idCommande);
            if (c != null) {
                c.getArticles().addAll(articleDAO.trouverParCommande(c.getId()));
            }
            return c;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur de connexion a la base : " + e.getMessage());
        }
    }

    // MODIFIE : avancer change le statut ET l'enregistre en base (+ historique)
    public void avancer(Commande commande) {

        if (commande.getStatut() == StatutCommande.ARRIVEE) {
            throw new IllegalStateException("La commande est deja arrivee.");
        }
        // AJOUT : impossible d'avancer une commande qui n'est pas en base
        if (commande.getId() == 0) {
            throw new IllegalStateException("Cette commande n'est pas enregistree.");
        }

        // le statut suivant dans l'ordre de l'enum
        StatutCommande[] tous = StatutCommande.values();
        StatutCommande ancien = commande.getStatut();
        StatutCommande nouveau = tous[ancien.ordinal() + 1];

        try {
            commande.setStatut(nouveau);
            commandeDAO.mettreAJourStatut(commande);                                   // statut en base
            historiqueDAO.creer(commande.getId(), ancien, nouveau, "Statut avance par l'admin");
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur de connexion a la base : " + e.getMessage());
        }
    }

    // MODIFIE : changerStatut change le statut ET l'enregistre en base (+ historique)
    public void changerStatut(Commande commande, StatutCommande cible) {

        // on peut sauter une etape, jamais reculer
        if (cible.ordinal() <= commande.getStatut().ordinal()) {
            throw new IllegalStateException("Retour en arriere interdit.");
        }
        // AJOUT : impossible de changer une commande qui n'est pas en base
        if (commande.getId() == 0) {
            throw new IllegalStateException("Cette commande n'est pas enregistree.");
        }

        StatutCommande ancien = commande.getStatut();
        try {
            commande.setStatut(cible);
            commandeDAO.mettreAJourStatut(commande);                                   // statut en base
            historiqueDAO.creer(commande.getId(), ancien, cible, "Statut change par l'admin");
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur de connexion a la base : " + e.getMessage());
        }
    }

}
