package app.service;

import app.dao.UtilisateurDAO;
import app.model.Role;
import app.model.Utilisateur;
import app.util.MotDePasse;

import java.sql.SQLException;

public class AuthService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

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
    public Utilisateur inscrire(String nom, String prenom, String email,
                                String telephone, String motDePasse){
        try {
            if (utilisateurDAO.trouverParTelephone(telephone) != null) {
                throw new IllegalStateException("Ce numero est deja utilise");
            }
            // nouveau mot de passe haché
            String empreinte = MotDePasse.hash(motDePasse);
            //nouvel utilisateur
            Utilisateur u = new Utilisateur(nom, prenom, email, telephone, empreinte, Role.CLIENT);
            //enregistrer
            utilisateurDAO.creer(u);
            return u;
        } catch (SQLException e){
            throw new IllegalStateException("Erreur de connexion a la base de donnees: " + e.getMessage());

        }
    }
}