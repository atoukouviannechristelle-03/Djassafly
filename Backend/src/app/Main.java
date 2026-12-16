package app;
import app.util.Database;
import java.sql.Connection;
import java.sql.SQLException;
import app.model.*;
import app.service.*;
import app.dao.UtilisateurDAO;
import app.dao.ClientDAO;
import app.dao.CommandeDAO;
import app.dao.ArticleDAO;
import app.dao.PaiementDAO;
import app.dao.HistoriqueStatutDAO;
import java.util.ArrayList;
import app.util.MotDePasse;
public class Main {
    public static void main(String[] args) throws Exception {
        try (Connection c = Database.getConnection()) {
            System.out.println("connexion OK");
        } catch (SQLException e) {
            System.out.println("ECHEC : " + e.getMessage());
        }
        Commande commande = new Commande(1);
        commande.ajouter(new Article("https://exemple.ci/robe", "Robe", "noire", "M", 125000, 1));
        commande.ajouter(new Article("https://exemple.ci/sac", "Sac", "beige", "U", 177500, 1));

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

        ClientDAO cdao = new ClientDAO();
        Client cli = new Client(u.getId(), "Cocody", "Abidjan", "Cote d'Ivoire");
        cdao.creer(cli);
        System.out.println("id client = " + cli.getId());

        Client retrouve = cdao.trouverParIdUtilisateur(u.getId());
        System.out.println("client retrouve : " + retrouve.getAdresse()
                + " / " + retrouve.getVille() + " / " + retrouve.getPays());

        // --- test CommandeDAO ---
        CommandeDAO commandeDAO = new CommandeDAO();

        Commande cmdDb = new Commande(cli.getId());
        cmdDb.ajouter(new Article("https://exemple.ci/robe", "Robe", "noire", "M", 125000, 1));
        cmdDb.ajouter(new Article("https://exemple.ci/sac", "Sac", "beige", "U", 177500, 1));

        commandeDAO.creer(cmdDb);
        System.out.println("id commande = " + cmdDb.getId());

        Paiement paiementDb = service.payer(cmdDb, "WAVE");
        commandeDAO.mettreAJourStatut(cmdDb);

        ArrayList<Commande> commandes = commandeDAO.trouverParClient(cli.getId());
        System.out.println("commandes du client : " + commandes.size()
                + " | statut=" + commandes.get(0).getStatut());

        // --- test ArticleDAO ---
        ArticleDAO articleDAO = new ArticleDAO();
        for (Article art : cmdDb.getArticles()) {
            articleDAO.creer(cmdDb.getId(), art);
            System.out.println("id article = " + art.getId_article());
        }

        ArrayList<Article> articlesDb = articleDAO.trouverParCommande(cmdDb.getId());
        System.out.println("articles de la commande : " + articlesDb.size());

        // --- test PaiementDAO ---
        PaiementDAO paiementDAO = new PaiementDAO();
        paiementDAO.creer(paiementDb);
        System.out.println("id paiement = " + paiementDb.getId());

        ArrayList<Paiement> paiementsDb = paiementDAO.trouverParCommande(cmdDb.getId());
        System.out.println("paiements de la commande : " + paiementsDb.size()
                + " | montant=" + paiementsDb.get(0).getMontant()
                + " | statut=" + paiementsDb.get(0).getStatut());

        // --- test HistoriqueStatutDAO ---
        HistoriqueStatutDAO historiqueDAO = new HistoriqueStatutDAO();
        historiqueDAO.creer(cmdDb.getId(), StatutCommande.PANIER, StatutCommande.PAYEE,
                "Paiement " + paiementDb.getMethode());
        System.out.println("historique enregistre");


        // --- test AuthService.inscrire ---
        Utilisateur nouveau = auth.inscrire(
                "Traore", "Ibrahim", "ibrahim@mail.ci",
                "0505050505", "secret123");
        System.out.println("inscription OK, id = " + nouveau.getId());

        Utilisateur connecte2 = auth.connecter("0505050505", "secret123");
        System.out.println("connecte : " + connecte2.getNom() + " | role=" + connecte2.getRole());

        try {
            auth.inscrire("Traore", "Ibrahim", "ibrahim2@mail.ci",
                    "0505050505", "autre");
        } catch (IllegalStateException e) {
            System.out.println("ERREUR attendue : " + e.getMessage());
        }
    }


}