package app;
import app.util.Database;
import java.sql.Connection;
import java.sql.SQLException;
import app.model.*;
import app.service.*;
import app.dao.UtilisateurDAO;
import app.dao.ClientDAO;
import app.util.MotDePasse;
public class Main {
    public static void main(String[] args) throws Exception {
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
        // --- test DAO utilisateur ---
        UtilisateurDAO udao = new UtilisateurDAO();

        Utilisateur u = new Utilisateur(
                "Kone", "Awa", "awa@mail.ci", "0707070707",
                MotDePasse.hash("mtfocus777"), Role.CLIENT);
        udao.creer(u);
        System.out.println("id genere = " + u.getId());

        Utilisateur relu = udao.trouverParTelephone("0707070707");
        System.out.println("relu : " + relu.getNom() + " " + relu.getPrenom()
                + " | role=" + relu.getRole());
        System.out.println("mdp = " + relu.getMotDePasse());

        // --- test AuthService ---
        AuthService auth = new AuthService();

        Utilisateur connecte = auth.connecter("0707070707", "mtfocus777");
        System.out.println("connecte : " + connecte.getNom() + " | role=" + connecte.getRole());

        try {
            auth.connecter("0707070707", "mauvais");
        } catch (IllegalStateException e) {
            System.out.println("ERREUR attendue : " + e.getMessage());
        }

        // --- test ClientDAO ---
        ClientDAO cdao = new ClientDAO();
        Client cli = new Client(u.getId(), "Cocody", "Abidjan", "Cote d'Ivoire");
        cdao.creer(cli);
        System.out.println("id client = " + cli.getId());
    }


}