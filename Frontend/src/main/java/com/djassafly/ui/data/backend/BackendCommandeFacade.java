package com.djassafly.ui.data.backend;

import app.dao.ArticleDAO;
import app.dao.CommandeDAO;
import app.model.Article;
import app.model.Commande;
import com.djassafly.ui.data.CommandeFacade;
import com.djassafly.ui.data.Session;
import com.djassafly.ui.data.dto.CommandeRow;
import com.djassafly.ui.data.dto.StatCardData;

import java.util.ArrayList;
import java.util.List;

public final class BackendCommandeFacade implements CommandeFacade {
    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final ArticleDAO articleDAO = new ArticleDAO();

    @Override
    public List<CommandeRow> commandes() {
        int clientId = Session.get().getClientId();
        if (clientId == 0) return List.of();
        try {
            List<CommandeRow> rows = new ArrayList<>();
            for (Commande commande : commandeDAO.trouverParClient(clientId)) {
                List<Article> articles = articleDAO.trouverParCommande(commande.getId());
                Article first = articles.isEmpty() ? null : articles.get(0);
                String article = first == null ? "Commande" : first.getNom();
                String source = first == null ? "-" : first.getLienProduit();
                String total = first == null ? "-" : first.total() + " FCFA";
                rows.add(new CommandeRow("DF-" + commande.getId(), Session.get().getDisplayName(),
                        source, article, total, total, "À affecter", commande.getStatut().name()));
            }
            return rows;
        } catch (java.sql.SQLException ex) {
            throw new IllegalStateException("Impossible de charger les commandes : " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<StatCardData> statistiques() {
        List<CommandeRow> rows = commandes();
        long paid = rows.stream().filter(row -> !"PANIER".equals(row.status())).count();
        return List.of(new StatCardData("Commandes", String.valueOf(rows.size()), "Depuis la base"),
                new StatCardData("Articles", String.valueOf(rows.size()), "Commandes enregistrées"),
                new StatCardData("Paiements", String.valueOf(paid), "Commandes payées"),
                new StatCardData("Notifications", "0", "Aucune notification"));
    }

    @Override
    public void ajouterArticle(String url, String nom, String taille, String couleur,
                               int quantite, String prixEur) {
        int clientId = Session.get().getClientId();
        if (clientId == 0) throw new IllegalStateException("Connectez-vous avec un compte client.");
        try {
            Commande commande = new Commande(clientId);
            commande.ajouter(new Article(url, nom, couleur, taille, parsePrice(prixEur), quantite));
            commandeDAO.creer(commande);
            articleDAO.creer(commande.getId(), commande.getArticles().get(0));
        } catch (java.sql.SQLException ex) {
            throw new IllegalStateException("Impossible d'enregistrer l'article : " + ex.getMessage(), ex);
        }
    }

    private int parsePrice(String value) {
        try { return Math.max(1, (int) Math.round(Double.parseDouble(value.replace(',', '.')) * 655.957)); }
        catch (RuntimeException ex) { throw new IllegalArgumentException("Prix invalide : " + value, ex); }
    }
}
