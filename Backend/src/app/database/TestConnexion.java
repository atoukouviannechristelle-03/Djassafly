package app.database;

import java.sql.Connection;

public class TestConnexion {

    public static void main(String[] args) {

        String sql = "SELECT id_utilisateur, nom, prenom, email, role FROM utilisateur";

        try (Connection connexion = ConnexionBD.getConnection();
             java.sql.Statement statement = connexion.createStatement();
             java.sql.ResultSet resultat = statement.executeQuery(sql)) {

            System.out.println("Liste des utilisateurs :");

            while (resultat.next()) {
                System.out.println(
                        resultat.getInt("id_utilisateur") + " | "
                                + resultat.getString("nom") + " | "
                                + resultat.getString("prenom") + " | "
                                + resultat.getString("email") + " | "
                                + resultat.getString("role")
                );
            }

        } catch (Exception e) {
            System.out.println("Erreur SQL : " + e.getMessage());
        }
    }
}