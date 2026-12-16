package app.dao;

import app.model.StatutCommande;
import app.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class HistoriqueStatutDAO {

    // ---------- ENREGISTRER UN CHANGEMENT DE STATUT ----------
    public void creer(int idCommande, StatutCommande ancien, StatutCommande nouveau,
                      String commentaire) throws SQLException {
        String sql = "INSERT INTO historique_statut (id_commande, ancien_statut, nouveau_statut, commentaire) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCommande);
            ps.setString(2, ancien.name());
            ps.setString(3, nouveau.name());
            ps.setString(4, commentaire);

            ps.executeUpdate();
        }
    }
}
