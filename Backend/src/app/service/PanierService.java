package app.service;

import app.model.Commande;

public class PanierService {
    public int calculerFrais(int montantArticles) {
        return montantArticles * 10 / 100 + 500;
    }


    public int totalAPayer(Commande commande) {
        int articles = commande.calculerTotal();
        int frais = calculerFrais(articles);
        return articles + frais;
    }

}

