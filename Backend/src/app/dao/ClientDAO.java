package app.dao;
import app.model.Client;
import app.util.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClientDAO {

    public void creer(Client c) throws SQLException{
        String sql="INSERT INTO client(id_utilisateur,adresse,ville,pays)"
                + "VALUES(?,?,?,?) RETURNING id_Client";
        try (Connection cn = Database.getConnection();
        PreparedStatement ps = cn.prepareStatement(sql)) {
        ps.setInt(1, c.getIdUtilisateur());
        ps.setString (2, c.getAdresse());
        ps.setString(3, c.getVille());
        ps.setString(4, c.getPays());

        try(ResultSet rs = ps.executeQuery()){
            if(rs.next()){
                c.setId(rs.getInt("id_client"));

            }
        }
        }
    }
}

/*
    private int id;
    private int idUtilisateur;
    private String adresse;
    private String ville;
    private String pays;
 */