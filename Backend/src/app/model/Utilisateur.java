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
    public int getId(){
        return this.id;
    };

    public String getNom(){
        return this.nom;
    };
    public String getPrenom(){
        return this.prenom;
    };
    public String getEmail(){
        return this.email;
    };
    public String getTelephone(){
        return this.telephone;
    };
    public String getMotDePasse(){
        return this.motDePasse;
    };
    public Role getRole(){
        return this.role;
    }
    public LocalDateTime getDateCreation(){
        return this.dateCreation;
    };


    public void setId(int id) {
        this.id = id;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
}


