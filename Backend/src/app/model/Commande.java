package app.model;

import java.util.ArrayList;

public class Commande {
    private int id;
    private int idClient;
    private StatutCommande statut;
    private ArrayList<Article> Articles = new ArrayList<>();

    // --- Infos lues dans la base, utiles pour l'affichage ---
    // Date de la commande au format "jj/mm/aaaa" (remplie par CommandeDAO)
    private String dateCommande;
    // Total enregistre dans la colonne commande.montant_total
    private int montantTotal;
    // Nom du client : rempli seulement pour la liste admin (sinon null)
    private String nomClient;
    // AJOUT : telephone du client (rempli par CommandeDAO pour le detail admin)
    private String telephoneClient;
    // AJOUT : "adresse, ville, pays" du client (rempli par CommandeDAO pour le detail admin)
    private String adresseClient;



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

    // ===== AJOUTS pour l'affichage (lus dans la base par CommandeDAO) =====

    // Date de la commande au format "jj/mm/aaaa"
    public String getDateCommande() {
        return this.dateCommande;
    }

    public void setDateCommande(String dateCommande) {
        this.dateCommande = dateCommande;
    }

    // Total enregistre en base (articles + frais de service)
    public int getMontantTotal() {
        return this.montantTotal;
    }

    public void setMontantTotal(int montantTotal) {
        this.montantTotal = montantTotal;
    }

    // Nom + prenom du client (liste et detail admin)
    public String getNomClient() {
        return this.nomClient;
    }

    public void setNomClient(String nomClient) {
        this.nomClient = nomClient;
    }

    // Telephone du client (detail admin)
    public String getTelephoneClient() {
        return this.telephoneClient;
    }

    public void setTelephoneClient(String telephoneClient) {
        this.telephoneClient = telephoneClient;
    }

    // Adresse complete "adresse, ville, pays" (detail admin)
    public String getAdresseClient() {
        return this.adresseClient;
    }

    public void setAdresseClient(String adresseClient) {
        this.adresseClient = adresseClient;
    }
}
