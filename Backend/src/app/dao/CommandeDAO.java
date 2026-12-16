package app.dao;

import app.model.Commande;
import app.model.StatutCommande;
import app.service.PanierService;
import app.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CommandeDAO {

    // ---------- CREATION ----------
    public void creer(Commande c) throws SQLException {
        int montantArticles = c.calculerTotal();
        int fraisService = new PanierService().calculerFrais(montantArticles);
        int montantTotal = montantArticles + fraisService;

        String sql = "INSERT INTO commande (id_client, montant_articles, frais_service, montant_total, statut_commande) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id_commande";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, c.getIdClient());
            ps.setInt(2, montantArticles);
            ps.setInt(3, fraisService);
            ps.setInt(4, montantTotal);
            ps.setString(5, c.getStatut().name());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    c.setId(rs.getInt("id_commande"));
                }
            }
        }
    }

    // ---------- MISE A JOUR DU STATUT ----------
    public void mettreAJourStatut(Commande c) throws SQLException {
        String sql = "UPDATE commande SET statut_commande = ? WHERE id_commande = ?";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, c.getStatut().name());
            ps.setInt(2, c.getId());

            ps.executeUpdate();
        }
    }

    // ---------- COMMANDES D'UN CLIENT ----------
    public ArrayList<Commande> trouverParClient(int idClient) throws SQLException {
        ArrayList<Commande> liste = new ArrayList<>();
        String sql = "SELECT id_commande, id_client, statut_commande "
                + "FROM commande WHERE id_client = ? ORDER BY id_commande";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idClient);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Commande c = new Commande(
                            rs.getInt("id_commande"),
                            rs.getInt("id_client"));
                    c.setStatut(StatutCommande.valueOf(rs.getString("statut_commande")));
                    liste.add(c);
                }
            }
        }
        return liste;
    }
}
