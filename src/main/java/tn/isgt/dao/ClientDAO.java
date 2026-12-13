package tn.isgt.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import tn.isgt.model.Client;
import tn.isgt.util.DBConnection;
import tn.isgt.util.GestionException;

public class ClientDAO {

    private Client lire(ResultSet rs) throws SQLException {
        return new Client(rs.getInt("id_client"), rs.getString("raison_sociale"), rs.getString("adresse"),
                rs.getString("telephone"), rs.getString("email"), rs.getString("identifiant_fiscal"),
                rs.getBoolean("actif"));
    }

    /** Liste des clients, avec recherche sur le nom, le telephone, l'email ou l'identifiant fiscal. */
    public List<Client> lister(String recherche, boolean actifsSeulement) throws SQLException {
        List<Client> liste = new ArrayList<>();
        String sql = "SELECT * FROM client WHERE (raison_sociale LIKE ? OR telephone LIKE ? OR email LIKE ? "
                + "OR identifiant_fiscal LIKE ?)";
        if (actifsSeulement) {
            sql += " AND actif = 1";
        }
        sql += " ORDER BY raison_sociale";
        String motif = "%" + (recherche == null ? "" : recherche.trim()) + "%";
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, motif);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(lire(rs));
                }
            }
        }
        return liste;
    }

    public Client trouver(int id) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM client WHERE id_client = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return lire(rs);
                }
            }
        }
        return null;
    }

    public void ajouter(Client c) throws SQLException {
        String sql = "INSERT INTO client(raison_sociale, adresse, telephone, email, identifiant_fiscal, actif) "
                + "VALUES (?,?,?,?,?,1)";
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getRaisonSociale());
            ps.setString(2, c.getAdresse());
            ps.setString(3, c.getTelephone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getIdentifiantFiscal());
            ps.executeUpdate();
        }
    }

    public void modifier(Client c) throws SQLException {
        String sql = "UPDATE client SET raison_sociale=?, adresse=?, telephone=?, email=?, identifiant_fiscal=? "
                + "WHERE id_client=?";
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getRaisonSociale());
            ps.setString(2, c.getAdresse());
            ps.setString(3, c.getTelephone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getIdentifiantFiscal());
            ps.setInt(6, c.getIdClient());
            ps.executeUpdate();
        }
    }

    public void changerActif(int id, boolean actif) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("UPDATE client SET actif = ? WHERE id_client = ?")) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /** Suppression possible seulement si le client n'a aucune commande (sinon on garde l'historique). */
    public void supprimer(int id) throws SQLException, GestionException {
        try (Connection cn = DBConnection.getConnection()) {
            try (PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM commande WHERE id_client = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        throw new GestionException("Ce client a déjà des commandes : désactivez-le plutôt que de le supprimer.");
                    }
                }
            }
            try (PreparedStatement ps = cn.prepareStatement("DELETE FROM client WHERE id_client = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        }
    }
}
