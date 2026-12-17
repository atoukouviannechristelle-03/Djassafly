package app.model;

public class Paiement {
    private int idCommande;
    private int id;
    private int montant;
    private String methode;
    private String reference;
    private StatutPaiement statut;


    public Paiement(int idCommande, int montant, String methode, String reference) {
        this.id = 0;
        this.idCommande = idCommande;
        this.montant = montant;
        this.methode = methode;
        this.reference = reference;
        this.statut = StatutPaiement.REUSSI;

    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setStatut(StatutPaiement statut) {
        this.statut = statut;
    }

    public int getIdCommande() {
        return this.idCommande;
    }

    public int getMontant() {
        return this.montant;
    }

    public String getMethode() {
        return this.methode;
    }

    public String getReference() {
        return this.reference;
    }

    public StatutPaiement getStatut() {
        return this.statut;
    }
}




