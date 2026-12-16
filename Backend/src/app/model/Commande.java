package app.model;

import java.util.ArrayList;

public class Commande {
    private int id;
    private int idClient;
    private StatutCommande statut;
    private ArrayList<Article> Articles = new ArrayList<>();



    public Commande(int idclient) {
        this.idClient = idclient;
        this.statut = StatutCommande.PANIER;
    }

    public Commande(int id ,int idclient) {
        this.id=id;
        this.idClient = idclient;
        this.statut = StatutCommande.PANIER;
    }




    public void ajouter(Article p) {
        Articles.add(p);
    }

    public ArrayList<Article> getArticles() {
        return Articles;
    }

    public int calculerTotal() {
        int somme = 0;
        for (Article a : Articles) {
            somme = somme + a.total();
        }
        return somme;
    }

    public int getId() {
        return id;
    }

    public int getIdClient() {
        return this.idClient;
    }
    public void setId(int id){
        this.id=id;
    }

    public StatutCommande getStatut() {
        return this.statut;
    }

    public void setStatut(StatutCommande statut) {
        this.statut = statut;
    }
}
