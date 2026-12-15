package app.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;

public class ConnexionBD {

    public static Connection getConnection() {

        Properties config = new Properties();

        try (FileInputStream fichier =
                     new FileInputStream("Backend/config.properties")) {

            config.load(fichier);

            String url = config.getProperty("db.url");
            String user = config.getProperty("db.user");
            String password = config.getProperty("db.password");

            Connection connexion =
                    DriverManager.getConnection(url, user, password);

            System.out.println("Connexion à Djassafly réussie !");
            return connexion;

        } catch (IOException | SQLException e) {
            System.out.println("Erreur de connexion : " + e.getMessage());
            return null;
        }
    }
}