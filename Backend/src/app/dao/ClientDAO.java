package app.dao;
import app.model.Client;
import app.model.Role;
import app.model.Utilisateur;
import app.util.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClientDAO {

    public void creer(Client c) throws SQLException {
        String sql = "INSERT INTO client(id_utilisateur,adresse,ville,pays)"
                + "VALUES(?,?,?,?) RETURNING id_Client";
        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, c.getIdUtilisateur());
            ps.setString(2, c.getAdresse());
            ps.setString(3, c.getVille());
            ps.setString(4, c.getPays());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    c.setId(rs.getInt("id_client"));

                }
            }
        }
    }

    public Client trouverParIdUtilisateur(int idUtilisateur) throws SQLException {
            String sql = "SELECT id_client, id_utilisateur, adresse, ville, pays "
                    + "FROM client WHERE id_utilisateur = ?";

            try (Connection cn = Database.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setInt(1, idUtilisateur);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Client(
                                rs.getInt("id_client"),
                                rs.getInt("id_utilisateur"),
                                rs.getString("adresse"),
                                rs.getString("ville"),
                                rs.getString("pays")
                        );
                    }
                }
            }
            return null;
        }
}