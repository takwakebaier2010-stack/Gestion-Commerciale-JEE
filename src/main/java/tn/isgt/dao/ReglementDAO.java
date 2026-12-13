package tn.isgt.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import tn.isgt.model.Reglement;
import tn.isgt.util.DBConnection;
import tn.isgt.util.GestionException;
import tn.isgt.util.Util;

/** Reglements (paiements) d'une facture. Plusieurs reglements possibles pour une meme facture. */
public class ReglementDAO {

    public List<Reglement> listerParFacture(int idFacture) throws SQLException {
        List<Reglement> liste = new ArrayList<>();
        String sql = "SELECT * FROM reglement WHERE id_facture = ? ORDER BY date_reglement, id_reglement";
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idFacture);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Reglement(rs.getInt("id_reglement"), rs.getDate("date_reglement").toLocalDate(),
                            rs.getBigDecimal("montant"), rs.getString("mode_reglement"),
                            rs.getString("reference"), rs.getInt("id_facture")));
                }
            }
        }
        return liste;
    }

    /**
     * Enregistre un reglement et met a jour le statut de la facture (une seule transaction).
     * Refuse : montant nul/negatif, montant superieur au reste a payer, facture annulee, date incoherente.
     */
    public void enregistrer(Reglement r, int idUtilisateur) throws SQLException, GestionException {
        if (r.getMontant() == null || r.getMontant().signum() <= 0) {
            throw new GestionException("Le montant du règlement doit être strictement positif.");
        }
        if (r.getMontant().stripTrailingZeros().scale() > 3) {
            throw new GestionException("Le montant ne peut pas avoir plus de 3 décimales.");
        }
        if (r.getDateReglement() == null) {
            throw new GestionException("La date du règlement est obligatoire.");
        }
        if (r.getDateReglement().isAfter(LocalDate.now())) {
            throw new GestionException("La date du règlement ne peut pas être dans le futur.");
        }

        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                // On verrouille la facture pour eviter deux reglements en meme temps
                BigDecimal ttc = null;
                String statut = null;
                LocalDate dateFacture = null;
                String numero = null;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT montant_ttc, statut, date_facture, numero FROM facture WITH (UPDLOCK) WHERE id_facture = ?")) {
                    ps.setInt(1, r.getIdFacture());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            ttc = rs.getBigDecimal(1);
                            statut = rs.getString(2);
                            dateFacture = rs.getDate(3).toLocalDate();
                            numero = rs.getString(4);
                        }
                    }
                }
                if (statut == null) {
                    throw new GestionException("Facture introuvable.");
                }
                if (statut.equals("ANNULEE")) {
                    throw new GestionException("Cette facture est annulée : aucun règlement possible.");
                }
                if (r.getDateReglement().isBefore(dateFacture)) {
                    throw new GestionException("Le règlement ne peut pas être antérieur à la date de la facture.");
                }

                BigDecimal dejaRegle;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT ISNULL(SUM(montant), 0) FROM reglement WHERE id_facture = ?")) {
                    ps.setInt(1, r.getIdFacture());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        dejaRegle = rs.getBigDecimal(1);
                    }
                }
                BigDecimal reste = ttc.subtract(dejaRegle);
                if (r.getMontant().compareTo(reste) > 0) {
                    throw new GestionException("Règlement refusé : le montant dépasse le reste à payer ("
                            + Util.money(reste) + " DT).");
                }

                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO reglement(date_reglement, montant, mode_reglement, reference, id_facture) VALUES (?,?,?,?,?)")) {
                    ps.setDate(1, java.sql.Date.valueOf(r.getDateReglement()));
                    ps.setBigDecimal(2, r.getMontant());
                    ps.setString(3, r.getModeReglement());
                    ps.setString(4, r.getReference());
                    ps.setInt(5, r.getIdFacture());
                    ps.executeUpdate();
                }

                // Nouveau statut de la facture
                String nouveauStatut = dejaRegle.add(r.getMontant()).compareTo(ttc) == 0 ? "REGLEE" : "PARTIELLEMENT_REGLEE";
                try (PreparedStatement ps = cn.prepareStatement("UPDATE facture SET statut = ? WHERE id_facture = ?")) {
                    ps.setString(1, nouveauStatut);
                    ps.setInt(2, r.getIdFacture());
                    ps.executeUpdate();
                }
                HistoriqueDAO.ajouter(cn, idUtilisateur, "REGLEMENT",
                        "Règlement de " + Util.money(r.getMontant()) + " DT sur la facture " + numero);
                cn.commit();
            } catch (SQLException | GestionException e) {
                cn.rollback();
                throw e;
            }
        }
    }
}
