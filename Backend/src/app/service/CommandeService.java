package app.service;

import app.model.*;

public class CommandeService {

    // le calcul des frais est dans PanierService : on ne le réécrit pas
    private PanierService panier = new PanierService();

    public Paiement payer(Commande commande, String methode) {

        //ON ne paie qu'une commande encore dans le panier
        if (commande.getStatut() != StatutCommande.PANIER) {
            throw new IllegalStateException("Cette commande est deja payee.");
        }

        // 2. on ne paie pas un panier vide
        if (commande.getArticles().isEmpty()) {
            throw new IllegalStateException("Le panier est vide.");
        }

        // 3. le montant (articles + 10% + 500)
        int montant = panier.totalAPayer(commande);

        // 4. une référence unique, sans base de données
        String reference = "SIMU-" + System.currentTimeMillis();

        // 5. le paiement
        Paiement paiement = new Paiement(commande.getId(), montant, methode, reference);

        // 6. la commande devient payée
        commande.setStatut(StatutCommande.PAYEE);

        return paiement;
    }

    public void avancer(Commande commande) {

        if (commande.getStatut() == StatutCommande.ARRIVEE) {
            throw new IllegalStateException("La commande est deja arrivee.");
        }

        // le statut suivant dans l'ordre de l'enum
        StatutCommande[] tous = StatutCommande.values();
        int suivant = commande.getStatut().ordinal() + 1;
        commande.setStatut(tous[suivant]);
    }

    public void changerStatut(Commande commande, StatutCommande cible) {

        // on peut sauter une étape, jamais reculer
        if (cible.ordinal() <= commande.getStatut().ordinal()) {
            throw new IllegalStateException("Retour en arriere interdit.");
        }

        commande.setStatut(cible);
    }
}