package app.service;

import app.dao.UtilisateurDAO;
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
}