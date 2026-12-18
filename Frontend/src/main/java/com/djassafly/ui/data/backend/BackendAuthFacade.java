package com.djassafly.ui.data.backend;

import app.dao.ClientDAO;
import app.model.Utilisateur;
import app.service.AuthService;
import com.djassafly.ui.data.AuthFacade;
import com.djassafly.ui.data.Role;
import com.djassafly.ui.data.Session;

public final class BackendAuthFacade implements AuthFacade {
    private final AuthService authService = new AuthService();
    private final ClientDAO clientDAO = new ClientDAO();

    @Override
    public AuthResult login(String telephone, String password) {
        if (telephone == null || telephone.isBlank() || password == null || password.isBlank()) {
            return new AuthResult(false, "Renseignez le téléphone et le mot de passe.", null, null, false);
        }
        try {
            Utilisateur user = authService.connecter(telephone.trim(), password);
            Role role = Role.valueOf(user.getRole().name());
            int clientId = 0;
            if (role == Role.CLIENT) {
                var client = clientDAO.trouverParIdUtilisateur(user.getId());
                if (client != null) clientId = client.getId();
            }
            Session session = Session.get();
            session.setRole(role);
            session.setDisplayName(user.getPrenom() + " " + user.getNom());
            session.setUserId(user.getId());
            session.setClientId(clientId);
            return new AuthResult(true, "Connexion réussie.", role, session.getDisplayName(),
                    user.isDoitChangerMotDePasse());
        } catch (RuntimeException ex) {
            return new AuthResult(false, ex.getMessage(), null, null, false);
        } catch (java.sql.SQLException ex) {
            return new AuthResult(false, "Base de données indisponible : " + ex.getMessage(), null, null, false);
        }
    }

    @Override
    public AuthResult register(String nom, String prenom, String email,
                               String telephone, String motDePasse,
                               String adresse, String ville, String pays) {
        try {
            Utilisateur user = authService.inscrireClient(
                    nom, prenom, email, telephone, motDePasse, adresse, ville, pays);
            return new AuthResult(true, "Compte créé.", Role.CLIENT,
                    user.getPrenom() + " " + user.getNom(), false);
        } catch (RuntimeException exception) {
            return new AuthResult(false, exception.getMessage(), null, null, false);
        }
    }
}
