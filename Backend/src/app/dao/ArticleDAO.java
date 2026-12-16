package app.dao;

import app.model.Article;
import app.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ArticleDAO {

    // ---------- CREATION ----------
    public void creer(int idCommande, Article a) throws SQLException {
        String sql = "INSERT INTO article (id_commande, lien_produit, nom_produit, taille, couleur, quantite, prix_unitaire) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id_article";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCommande);
            ps.setString(2, a.getLienProduit());
            ps.setString(3, a.getNom());
            ps.setString(4, a.getTaille());
            ps.setString(5, a.getCouleur());
            ps.setInt(6, a.getQuantite());
            ps.setInt(7, a.getPrix_Unitaire());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    a.setId_article(rs.getInt("id_article"));
                }
            }
        }
    }

    // ---------- ARTICLES D'UNE COMMANDE ----------
    public ArrayList<Article> trouverParCommande(int idCommande) throws SQLException {
        ArrayList<Article> liste = new ArrayList<>();
        String sql = "SELECT id_article, lien_produit, nom_produit, taille, couleur, quantite, prix_unitaire "
                + "FROM article WHERE id_commande = ? ORDER BY id_article";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCommande);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Article(
                            rs.getInt("id_article"),
                            rs.getString("lien_produit"),
                            rs.getString("nom_produit"),
                            rs.getString("couleur"),
                            rs.getString("taille"),
                            rs.getInt("prix_unitaire"),
                            rs.getInt("quantite")
                    ));
                }
            }
        }
        return liste;
    }
}
