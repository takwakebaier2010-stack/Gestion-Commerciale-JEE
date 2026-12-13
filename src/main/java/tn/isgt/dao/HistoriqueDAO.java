package tn.isgt.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import tn.isgt.model.Historique;
import tn.isgt.util.DBConnection;

/** Enregistre et affiche l'historique des operations. */
public class HistoriqueDAO {

    /** Ajoute une trace en utilisant une connexion deja ouverte (meme transaction que l'operation). */
    public static void ajouter(Connection cn, int idUtilisateur, String action, String details) throws SQLException {
        String sql = "INSERT INTO historique(id_utilisateur, action, details) VALUES (?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            if (idUtilisateur > 0) {
                ps.setInt(1, idUtilisateur);
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, action);
            ps.setString(3, details);
            ps.executeUpdate();
        }
    }

    /** Ajoute une trace avec sa propre connexion. */
    public static void ajouter(int idUtilisateur, String action, String details) throws SQLException {
        try (Connection cn = DBConnection.getConnection()) {
            ajouter(cn, idUtilisateur, action, details);
        }
    }

    public List<Historique> lister(int limite) throws SQLException {
        List<Historique> liste = new ArrayList<>();
        String sql = "SELECT TOP (?) h.id_historique, h.date_operation, h.action, h.details, "
                + "ISNULL(u.prenom + ' ' + u.nom, '-') AS utilisateur "
                + "FROM historique h LEFT JOIN utilisateur u ON u.id_utilisateur = h.id_utilisateur "
                + "ORDER BY h.id_historique DESC";
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Historique(rs.getInt("id_historique"),
                            rs.getTimestamp("date_operation").toLocalDateTime(),
                            rs.getString("utilisateur"), rs.getString("action"), rs.getString("details")));
                }
            }
        }
        return liste;
    }
}
