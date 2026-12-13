package tn.isgt.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import tn.isgt.model.Produit;
import tn.isgt.util.DBConnection;
import tn.isgt.util.GestionException;

public class ProduitDAO {

    private Produit lire(ResultSet rs) throws SQLException {
        return new Produit(rs.getInt("id_produit"), rs.getString("reference"), rs.getString("designation"),
                rs.getBigDecimal("prix_ht"), rs.getBigDecimal("taux_tva"), rs.getInt("quantite_stock"),
                rs.getBoolean("actif"));
    }

    /** Recherche par reference ou designation. */
    public List<Produit> lister(String recherche, boolean actifsSeulement) throws SQLException {
        List<Produit> liste = new ArrayList<>();
        String sql = "SELECT * FROM produit WHERE (reference LIKE ? OR designation LIKE ?)";
        if (actifsSeulement) {
            sql += " AND actif = 1";
        }
        sql += " ORDER BY designation";
        String motif = "%" + (recherche == null ? "" : recherche.trim()) + "%";
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, motif);
            ps.setString(2, motif);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(lire(rs));
                }
            }
        }
        return liste;
    }

    public Produit trouver(int id) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM produit WHERE id_produit = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return lire(rs);
                }
            }
        }
        return null;
    }

    private boolean referenceExiste(Connection cn, String reference, int idExclu) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT COUNT(*) FROM produit WHERE reference = ? AND id_produit <> ?")) {
            ps.setString(1, reference);
            ps.setInt(2, idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** Ajoute (id = 0) ou modifie un produit. */
    public void enregistrer(Produit p) throws SQLException, GestionException {
        try (Connection cn = DBConnection.getConnection()) {
            if (referenceExiste(cn, p.getReference(), p.getIdProduit())) {
                throw new GestionException("La référence « " + p.getReference() + " » existe déjà.");
            }
            if (p.getIdProduit() == 0) {
                String sql = "INSERT INTO produit(reference, designation, prix_ht, taux_tva, quantite_stock, actif) "
                        + "VALUES (?,?,?,?,?,1)";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, p.getReference());
                    ps.setString(2, p.getDesignation());
                    ps.setBigDecimal(3, p.getPrixHt());
                    ps.setBigDecimal(4, p.getTauxTva());
                    ps.setInt(5, p.getQuantiteStock());
                    ps.executeUpdate();
                }
            } else {
                String sql = "UPDATE produit SET reference=?, designation=?, prix_ht=?, taux_tva=?, quantite_stock=? "
                        + "WHERE id_produit=?";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, p.getReference());
                    ps.setString(2, p.getDesignation());
                    ps.setBigDecimal(3, p.getPrixHt());
                    ps.setBigDecimal(4, p.getTauxTva());
                    ps.setInt(5, p.getQuantiteStock());
                    ps.setInt(6, p.getIdProduit());
                    ps.executeUpdate();
                }
            }
        }
    }

    public void changerActif(int id, boolean actif) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("UPDATE produit SET actif = ? WHERE id_produit = ?")) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }
}
