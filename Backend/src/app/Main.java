package app;

import app.model.*;
import app.service.AuthService;
import app.service.CommandeService;
import app.util.Database;

import java.sql.Connection;
import java.util.ArrayList;

public class Main {

    // Test complet des 6 ecrans, du debut a la fin (tout passe par les services)
    public static void main(String[] args) throws Exception {

        // 0. la base repond ?
        try (Connection c = Database.getConnection()) {
            System.out.println("connexion OK");
        }

        AuthService auth = new AuthService();
        CommandeService service = new CommandeService();

        // ===== 1. INSCRIPTION (ecran 2) : utilisateur + fiche client =====
        System.out.println("\n--- 1. Inscription ---");
        Utilisateur nouveau = auth.inscrire(
                "Traore", "Ibrahim", "ibrahim@mail.ci", "0505050505", "secret123",
                "Yopougon", "Abidjan", "Cote d'Ivoire");
        System.out.println("utilisateur cree : id=" + nouveau.getId() + " | " + nouveau.getNom());

        // numero deja utilise -> doit refuser
        try {
            auth.inscrire("Traore", "Ibrahim", "ibrahim2@mail.ci", "0505050505", "autre",
                    "Yopougon", "Abidjan", "Cote d'Ivoire");
        } catch (IllegalStateException e) {
            System.out.println("ERREUR attendue : " + e.getMessage());
        }

        // ===== 2. CONNEXION + recuperer le client (ecran 1) =====
        System.out.println("\n--- 2. Connexion + client ---");
        Utilisateur connecte = auth.connecter("0505050505", "secret123");
        System.out.println("connecte : " + connecte.getNom() + " | role=" + connecte.getRole());

        try {
            auth.connecter("0505050505", "mauvais");
        } catch (IllegalStateException e) {
            System.out.println("ERREUR attendue : " + e.getMessage());
        }

        Client client = auth.trouverClient(connecte.getId());
        System.out.println("id client = " + client.getId() + " | " + client.getAdresse()
                + " / " + client.getVille() + " / " + client.getPays());

        // ===== 3. PANIER (ecran 3) : commande + articles en base =====
        System.out.println("\n--- 3. Panier enregistre ---");
        Commande commande = new Commande(client.getId());
        commande.ajouter(new Article("https://exemple.ci/robe", "Robe", "noire", "M", 125000, 1));
        commande.ajouter(new Article("https://exemple.ci/sac", "Sac", "beige", "U", 177500, 1));

        service.enregistrer(commande);
        System.out.println("commande id = " + commande.getId()
                + " | total articles = " + commande.calculerTotal());

        // ===== 4. PAIEMENT (ecran 4) : paiement + statut PAYEE + historique en base =====
        System.out.println("\n--- 4. Paiement ---");
        Paiement paiement = service.payer(commande, "WAVE");
        System.out.println("paiement " + paiement.getReference() + " : "
                + paiement.getMontant() + " FCFA via "
                + paiement.getMethode() + " (" + paiement.getStatut() + ")");
        System.out.println("statut commande : " + commande.getStatut());

        // payer deux fois -> doit refuser
        try {
            service.payer(commande, "WAVE");
        } catch (IllegalStateException e) {
            System.out.println("ERREUR attendue : " + e.getMessage());
        }

        // ===== 5. SUIVI CLIENT (ecran 5) : relu depuis la base =====
        System.out.println("\n--- 5. Suivi client ---");
        ArrayList<Commande> mesCommandes = service.listerParClient(client.getId());
        Commande c0 = mesCommandes.get(0);
        System.out.println("commandes du client : " + mesCommandes.size()
                + " | #" + c0.getId()
                + " du " + c0.getDateCommande()
                + " | " + c0.getMontantTotal() + " FCFA"
                + " | " + c0.getStatut()
                + " | " + c0.getArticles().size() + " article(s)");

        Paiement p0 = service.trouverPaiement(c0.getId());
        System.out.println("paiement relu : " + p0.getMethode() + " " + p0.getReference()
                + " (" + p0.getStatut() + ")");

        // ===== 6. ADMIN (ecran 6) : liste, detail, avancer, changerStatut =====
        System.out.println("\n--- 6. Admin ---");
        ArrayList<Commande> toutes = service.listerToutes();
        Commande premiere = toutes.get(0);
        System.out.println("toutes les commandes : " + toutes.size()
                + " | premiere : #" + premiere.getId()
                + " " + premiere.getNomClient()
                + " " + premiere.getMontantTotal() + " FCFA " + premiere.getStatut());

        Commande detail = service.trouverParId(c0.getId());
        System.out.println("detail client : " + detail.getNomClient()
                + " | " + detail.getTelephoneClient()
                + " | " + detail.getAdresseClient()
                + " | " + detail.getArticles().size() + " article(s)");

        service.avancer(detail);
        System.out.println("avancer -> " + detail.getStatut());

        // reculer -> doit refuser
        try {
            service.changerStatut(detail, StatutCommande.PAYEE);
        } catch (IllegalStateException e) {
            System.out.println("ERREUR attendue : " + e.getMessage());
        }

        // sauter une etape en avant -> autorise
        service.changerStatut(detail, StatutCommande.RECUE_ENTREPOT);
        System.out.println("changerStatut -> " + detail.getStatut());

        // relire en base pour prouver que le statut a bien ete enregistre
        Commande relu = service.trouverParId(c0.getId());
        System.out.println("statut relu en base : " + relu.getStatut());

        System.out.println("\nTOUT EST OK");
    }
}
