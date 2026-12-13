package tn.isgt.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import tn.isgt.model.Statistiques;
import tn.isgt.util.DBConnection;

/** Indicateurs du tableau de bord. */
public class StatsDAO {

    public Statistiques calculer() throws SQLException {
        Statistiques s = new Statistiques();
        try (Connection cn = DBConnection.getConnection()) {
            // Commandes (hors brouillons et commandes annulees)
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT COUNT(*), ISNULL(SUM(CASE WHEN statut IN ('VALIDEE','PARTIELLEMENT_LIVREE') THEN 1 ELSE 0 END), 0) "
                    + "FROM commande WHERE statut NOT IN ('BROUILLON','ANNULEE')");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                s.setNbCommandes(rs.getInt(1));
                s.setNbCommandesALivrer(rs.getInt(2));
            }
            // Ventes = total TTC des factures non annulees
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT ISNULL(SUM(montant_ttc), 0) FROM facture WHERE statut <> 'ANNULEE'");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                s.setMontantVentes(rs.getBigDecimal(1));
            }
            // Factures non reglees (ou partiellement) et reste a payer
            // On calcule d'abord le reste de chaque facture dans une sous-requete, puis on additionne
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT COUNT(*), ISNULL(SUM(t.reste), 0) FROM ("
                    + "SELECT f.montant_ttc - ISNULL((SELECT SUM(r.montant) FROM reglement r "
                    + "WHERE r.id_facture = f.id_facture), 0) AS reste "
                    + "FROM facture f WHERE f.statut IN ('NON_REGLEE','PARTIELLEMENT_REGLEE')) t");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                s.setNbFacturesNonReglees(rs.getInt(1));
                s.setResteAPayer(rs.getBigDecimal(2));
            }
            // Reglements (hors factures annulees)
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT COUNT(*), ISNULL(SUM(r.montant), 0) FROM reglement r "
                    + "JOIN facture f ON f.id_facture = r.id_facture WHERE f.statut <> 'ANNULEE'");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                s.setNbReglements(rs.getInt(1));
                s.setMontantReglements(rs.getBigDecimal(2));
            }
        }
        return s;
    }
}