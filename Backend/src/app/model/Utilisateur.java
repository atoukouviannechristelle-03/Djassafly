package app.model;

import java.time.LocalDateTime;

public class Utilisateur {
    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String motDePasse;
    private Role role;
    private LocalDateTime dateCreation;

    public Utilisateur(String nom, String prenom, String email, String telephone, String motDePasse, Role role) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.role = role;
        this.telephone = telephone;
        this.motDePasse = motDePasse;
    }

    public Utilisateur(int id, String nom, String prenom, String email, String telephone, String motDePasse, Role role) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.role = role;
        this.telephone = telephone;
        this.motDePasse = motDePasse;
    }
}
