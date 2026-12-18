package com.djassafly.ui.data.mock;

import com.djassafly.ui.data.AuthFacade;
import com.djassafly.ui.data.Role;

public final class MockAuthFacade implements AuthFacade {
    @Override
    public AuthResult login(String telephone, String password) {
        if (telephone == null || telephone.isBlank() || password == null || password.isBlank()) {
            return new AuthResult(false, "Renseignez le téléphone et le mot de passe.",
                    null, null, false);
        }
        String normalized = telephone.trim().toLowerCase();
        Role role;
        if ("admin@djassafly.com".equals(normalized) && "Admin123!".equals(password)) {
            role = Role.ADMIN;
        } else if ("transitaire@djassafly.com".equals(normalized) && "Transit123!".equals(password)) {
            role = Role.TRANSITAIRE;
        } else if ("client@djassafly.com".equals(normalized) && "Client123!".equals(password)) {
            role = Role.CLIENT;
        } else if (normalized.startsWith("99")) {
            role = Role.ADMIN;
        } else if (normalized.startsWith("88")) {
            role = Role.TRANSITAIRE;
        } else if (normalized.matches("[0-9+]{8,15}")) {
            role = Role.CLIENT;
        } else {
            return new AuthResult(false, "E-mail ou mot de passe incorrect.",
                    null, null, false);
        }
        String name = role == Role.ADMIN ? "Admin Principal"
                : role == Role.TRANSITAIRE ? "Hub Paris - CDG"
                : "Client Djassafly";
        return new AuthResult(true, "Connexion réussie.", role, name, false);
    }

    @Override
    public AuthResult register(String nom, String prenom, String email,
                               String telephone, String motDePasse,
                               String adresse, String ville, String pays) {
        return new AuthResult(true, "Compte créé.", Role.CLIENT, prenom + " " + nom, false);
    }
}
