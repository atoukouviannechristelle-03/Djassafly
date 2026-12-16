package app.model;

public class Client {
    private int id;
    private int idUtilisateur;
    private String adresse;
    private String ville;
    private String pays;

    public Client(int id, int idUtilisateur, String adresse, String ville, String pays) {
        this.id = id;
        this.idUtilisateur = idUtilisateur;
        this.adresse = adresse;
        this.ville = ville;
        this.pays = pays;
    }

    public Client(int idUtilisateur, String adresse, String ville, String pays){
        this.idUtilisateur= idUtilisateur;
        this.adresse = adresse;
        this.ville = ville;
        this.pays = pays;
    }


    public int getId() {
        return this.id;
    }

    public int getIdUtilisateur() {
        return this.idUtilisateur;
    }

    public String getAdresse() {
        return this.adresse;
    }

    public String getVille() {
        return this.ville;
    }

    public String getPays() {
        return this.pays;
    }

    public void setId(int id){
        this.id=id;
    }

}



