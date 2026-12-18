package com.djassafly.ui.data;

public interface AuthFacade {
    AuthResult login(String telephone, String password);
    AuthResult register(String nom, String prenom, String email,
                        String telephone, String motDePasse,
                        String adresse, String ville, String pays);

    record AuthResult(boolean success, String message, Role role,
                      String displayName, boolean mustChangePassword) {
    }
}
