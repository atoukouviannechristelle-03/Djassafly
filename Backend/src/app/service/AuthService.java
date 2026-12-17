package app.service;

import app.dao.ClientDAO;
import app.dao.UtilisateurDAO;
import app.model.Client;
import app.model.Role;
import app.model.Utilisateur;
import app.util.MotDePasse;

import java.sql.SQLException;

public class AuthService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    // AJOUT : ce DAO sert a enregistrer et relire la fiche client (adresse de livraison)
    private final ClientDAO clientDAO = new ClientDAO();

    public Utilisateur connecter(String telephone, String motDePasse) {
        try {
            Utilisateur u = utilisateurDAO.trouverParTelephone(telephone);

            if (u == null) {
                throw new IllegalStateException("Numero ou mot de passe incorrect.");
            }

            String empreinte = MotDePasse.hash(motDePasse);
            if (!empreinte.equals(u.getMotDePasse())) {
                throw new IllegalStateException("Numero ou mot de passe incorrect.");
            }

            return u;

        } catch (SQLException e) {
            throw new IllegalStateException("Erreur de connexion a la base : " + e.getMessage());
        }
    }

    // MODIFIE : on ajoute adresse, ville, pays pour creer la fiche client en meme temps
    public Utilisateur inscrire(String nom, String prenom, String email,
                                String telephone, String motDePasse,
                                String adresse, String ville, String pays) {
        try {
            // 1. verifier que le numero n'est pas deja pris
            if (utilisateurDAO.trouverParTelephone(telephone) != null) {
                throw new IllegalStateException("Ce numero est deja utilise.");
            }

            // 2. hachage du mot de passe + creation de l'utilisateur en memoire
            String empreinte = MotDePasse.hash(motDePasse);
            Utilisateur u = new Utilisateur(nom, prenom, email, telephone, empreinte, Role.CLIENT);

            // 3. enregistrer l'utilisateur : la base remplit u.getId()
            utilisateurDAO.creer(u);

            // AJOUT : 4. creer la fiche client reliee a cet utilisateur (u.getId())
            Client client = new Client(u.getId(), adresse, ville, pays);
            // AJOUT : 5. l'enregistrer dans la table client (la base remplit client.getId())
            clientDAO.creer(client);

            return u;

        } catch (SQLException e) {
            throw new IllegalStateException("Erreur de connexion a la base : " + e.getMessage());
        }
    }

    // AJOUT : apres la connexion, le Front appelle ceci avec utilisateur.getId()
    // pour obtenir le Client (et surtout client.getId() = idClient).
    // Cet idClient sert ensuite a creer une commande et a retrouver ses commandes.
    public Client trouverClient(int idUtilisateur) {
        try {
            return clientDAO.trouverParIdUtilisateur(idUtilisateur);
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur de connexion a la base : " + e.getMessage());
        }
    }

}
