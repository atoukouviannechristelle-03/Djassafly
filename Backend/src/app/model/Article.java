package app.model;

public class Article {
    private String nom;
    private String couleur;
    private int prix_Unitaire;
    private int quantite;

    public Article(String nom_article, String couleur_article, int prix_article, int quantite) {
        this.nom = nom_article;
        this.couleur = couleur_article;
        this.prix_Unitaire = prix_article;
        this.quantite = quantite;
    }

    public String getNom() {
        return this.nom;
    }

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
