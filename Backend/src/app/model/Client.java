package app.model;

public class Client {
    private int id;
    private String nom;
    private String prenoms;
    private String telephone;
    private String MotDePasse;

    public Client(int id, String nom, String prenoms, String telephone, String MDP_client) {
        this.id = id;
        this.nom = nom;
        this.prenoms = prenoms;
        this.telephone = telephone;
        this.MotDePasse = MDP_client;
    }

    public int getId() {
        return this.id;
    }

    public String getNom() {
        return this.nom;
    }

    public String getPrenoms() {
        return this.prenoms;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public String getMotDePasse() {
        return this.MotDePasse;
    }

}



