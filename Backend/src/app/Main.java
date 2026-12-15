package app;
import app.util.Database;
import java.sql.Connection;
import java.sql.SQLException;
import app.model.*;
import app.service.*;

public class Main {

    public static void main(String[] args) {
        try (Connection c = Database.getConnection()) {
            System.out.println("connexion OK");
        } catch (SQLException e) {
            System.out.println("ECHEC : " + e.getMessage());
        }
        Commande commande = new Commande(1);
        commande.ajouter(new Article("Robe", "noire", 125000, 1));
        commande.ajouter(new Article("Sac", "beige", 177500, 1));

        CommandeService service = new CommandeService();

        Paiement paiement = service.payer(commande, "WAVE");
        System.out.println("Paiement " + paiement.getReference() + " : "
                + paiement.getMontant() + " FCFA via "
                + paiement.getMethode() + " (" + paiement.getStatut() + ")");
        System.out.println("Statut : " + commande.getStatut());

        for (int i = 0; i < 4; i++) {
            service.avancer(commande);
            System.out.println("-> " + commande.getStatut());
        }

        try {
            service.payer(commande, "WAVE");
        } catch (IllegalStateException e) {
            System.out.println("ERREUR attendue : " + e.getMessage());
        }
    }

}