package app.model;

import java.util.ArrayList;

public class Commande {
    private int idClient;

    private StatutCommande statut;

    private ArrayList<Article> Articles = new ArrayList<>();

    public Commande(int idclient) {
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
    public StatutCommande getStatut(){
        return this.statut;
    }
    public void setStatut(StatutCommande statut){
        this.statut=statut;
    }
}
