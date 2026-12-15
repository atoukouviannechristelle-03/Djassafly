package app.dao;

import app.model.Role;
import app.model.Utilisateur;
import app.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UtilisateurDAO {

    // ---------- INSCRIPTION ----------
    public void creer(Utilisateur u) throws SQLException {
        String sql = "INSERT INTO utilisateur (nom, prenom, email, telephone, mot_de_passe, role) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id_utilisateur";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getTelephone());
            ps.setString(5, u.getMotDePasse());
            ps.setString(6, u.getRole().name());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    u.setId(rs.getInt("id_utilisateur"));
                }
            }
        }
    }

    // ---------- CONNEXION ----------
    public Utilisateur trouverParTelephone(String telephone) throws SQLException {
        String sql = "SELECT id_utilisateur, nom, prenom, email, telephone, mot_de_passe, role "
                + "FROM utilisateur WHERE telephone = ?";

        try (Connection cn = Database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, telephone);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Utilisateur(
                            rs.getInt("id_utilisateur"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("email"),
                            rs.getString("telephone"),
                            rs.getString("mot_de_passe"),
                            Role.valueOf(rs.getString("role"))
                    );
                }
            }
        }
        return null;   // aucun utilisateur avec ce telephone
    }
}