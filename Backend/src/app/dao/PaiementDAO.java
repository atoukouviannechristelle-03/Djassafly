package app.dao;

import app.model.Paiement;
import app.model.StatutPaiement;
import app.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PaiementDAO {

    // ---------- CREATION ----------
    public void creer(Paiement p) throws SQLException {
        String sql = "INSERT INTO paiement (id_commande, montant_paye, mode_paiement, statut_paiement, reference_transaction) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id_paiement";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, p.getIdCommande());
            ps.setInt(2, p.getMontant());
            ps.setString(3, p.getMethode());
            ps.setString(4, p.getStatut().name());
            ps.setString(5, p.getReference());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    p.setId(rs.getInt("id_paiement"));
                }
            }
        }
    }

    // ---------- PAIEMENTS D'UNE COMMANDE ----------
    public ArrayList<Paiement> trouverParCommande(int idCommande) throws SQLException {
        ArrayList<Paiement> liste = new ArrayList<>();
        String sql = "SELECT id_paiement, id_commande, montant_paye, mode_paiement, "
                + "statut_paiement, reference_transaction "
                + "FROM paiement WHERE id_commande = ? ORDER BY id_paiement";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCommande);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Paiement p = new Paiement(
                            rs.getInt("id_commande"),
                            rs.getInt("montant_paye"),
                            rs.getString("mode_paiement"),
                            rs.getString("reference_transaction")
                    );
                    p.setId(rs.getInt("id_paiement"));
                    p.setStatut(StatutPaiement.valueOf(rs.getString("statut_paiement")));
                    liste.add(p);
                }
            }
        }
        return liste;
    }
}
