package app.model;

public class Article {
    private int id_article;
    private String lienProduit;
    private String taille;
    private String nom;
    private String couleur;
    private int prix_Unitaire;
    private int quantite;

    public Article(int id_article ,String lienProduit,String nom_article,  String couleur_article,String taille , int prix_article, int quantite) {
        this.id_article=id_article;
        this.lienProduit=lienProduit;
        this.taille=taille;
        this.nom = nom_article;
        this.couleur = couleur_article;
        this.prix_Unitaire = prix_article;
        this.quantite = quantite;
    }

    public Article(String lienProduit,String nom_article,  String couleur_article,String taille , int prix_article, int quantite) {
        this.lienProduit=lienProduit;
        this.taille=taille;
        this.nom = nom_article;
        this.couleur = couleur_article;
        this.prix_Unitaire = prix_article;
        this.quantite = quantite;
    }

    public void setId_article(int id){
        this.id_article=id;
    }


    public int getId_article(){return this.id_article;}

    public String getNom() {
        return this.nom;
    }

    public String getLienProduit(){return this.lienProduit;}

    public String getTaille(){return this.taille; }

    public String getCouleur() {
        return this.couleur;
    }

    public int getPrix_Unitaire() {
        return this.prix_Unitaire;
    }

    public int getQuantite() {
        return this.quantite;
    }

    public int total() {
        return this.prix_Unitaire * this.quantite;
    }
}
