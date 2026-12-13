package tn.isgt.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gere la connexion a SQL Server.
 * Les parametres (url, login, mot de passe) sont lus dans le fichier db.properties.
 */
public class DBConnection {

    private static String url;
    private static String user;
    private static String password;
    private static boolean charge = false;

    // Lecture du fichier db.properties (une seule fois)
    private static void chargerParametres() throws SQLException {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new SQLException("Fichier db.properties introuvable.");
            }
            Properties p = new Properties();
            p.load(in);
            url = p.getProperty("db.url");
            user = p.getProperty("db.user");
            password = p.getProperty("db.password");
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            charge = true;
        } catch (SQLException e) {
            throw e;
        } catch (Exception e) {
            throw new SQLException("Impossible de charger la configuration de la base : " + e.getMessage(), e);
        }
    }

    public static Connection getConnection() throws SQLException {
        if (!charge) {
            chargerParametres();
        }
        return DriverManager.getConnection(url, user, password);
    }
}
