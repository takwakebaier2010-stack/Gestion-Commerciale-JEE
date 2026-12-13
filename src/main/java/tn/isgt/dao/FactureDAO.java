package tn.isgt.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tn.isgt.model.BonLivraison;
import tn.isgt.model.Facture;
import tn.isgt.model.LigneBL;
import tn.isgt.model.LigneFacture;
import tn.isgt.util.DBConnection;
import tn.isgt.util.GestionException;
import tn.isgt.util.Util;

/**
 * Factures.
 * Choix de conception : une facture porte sur UNE commande et regroupe les lignes d'un ou plusieurs BL
 * de cette commande qui n'ont pas encore ete facturees. Chaque ligne de BL ne peut etre facturee qu'une fois
 * (sauf si la facture est annulee).
 */
public class FactureDAO {

    private static final String SELECT_FACTURE = "SELECT f.*, c.numero AS cmd_numero, cl.id_client, cl.raison_sociale, "
            + "ISNULL((SELECT SUM(r.montant) FROM reglement r WHERE r.id_facture = f.id_facture), 0) AS regle "
            + "FROM facture f JOIN commande c ON c.id_commande = f.id_commande "
            + "JOIN client cl ON cl.id_client = c.id_client ";

    private Facture lire(ResultSet rs) throws SQLException {
        Facture f = new Facture(rs.getInt("id_facture"), rs.getString("numero"), rs.getDate("date_facture").toLocalDate(),
                rs.getBigDecimal("montant_ht"), rs.getBigDecimal("montant_tva"), rs.getBigDecimal("montant_ttc"),
                rs.getString("statut"), rs.getInt("id_commande"));
        f.setCommandeNumero(rs.getString("cmd_numero"));
        f.setClientNom(rs.getString("raison_sociale"));
        f.setIdClient(rs.getInt("id_client"));
        f.setTotalRegle(rs.getBigDecimal("regle"));
        return f;
    }

    /** Recherche des factures par numero, client ou statut. idClient / idCommande = 0 : pas de filtre. */
    public List<Facture> lister(String numero, String client, String statut, int idClient, int idCommande)
            throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_FACTURE + "WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (numero != null && !numero.isEmpty()) {
            sql.append(" AND f.numero LIKE ?");
            params.add("%" + numero + "%");
        }
        if (client != null && !client.isEmpty()) {
            sql.append(" AND cl.raison_sociale LIKE ?");
            params.add("%" + client + "%");
        }
        if (statut != null && !statut.isEmpty()) {
            sql.append(" AND f.statut = ?");
            params.add(statut);
        }
        if (idClient > 0) {
            sql.append(" AND cl.id_client = ?");
            params.add(idClient);
        }
        if (idCommande > 0) {
            sql.append(" AND f.id_commande = ?");
            params.add(idCommande);
        }
        sql.append(" ORDER BY f.date_facture DESC, f.id_facture DESC");

        List<Facture> liste = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(lire(rs));
                }
            }
        }
        return liste;
    }

    /** Facture complete : lignes et reglements. */
    public Facture trouver(int id) throws SQLException {
        Facture f = null;
        try (Connection cn = DBConnection.getConnection()) {
            try (PreparedStatement ps = cn.prepareStatement(SELECT_FACTURE + "WHERE f.id_facture = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        f = lire(rs);
                    }
                }
            }
            if (f == null) {
                return null;
            }
            String sql = "SELECT lf.*, p.reference, p.designation, b.numero AS bl_numero "
                    + "FROM ligne_facture lf JOIN ligne_bl lb ON lb.id_ligne_bl = lf.id_ligne_bl "
                    + "JOIN bon_livraison b ON b.id_bl = lb.id_bl "
                    + "JOIN ligne_commande lc ON lc.id_ligne = lb.id_ligne_commande "
                    + "JOIN produit p ON p.id_produit = lc.id_produit "
                    + "WHERE lf.id_facture = ? ORDER BY lf.id_ligne_facture";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LigneFacture l = new LigneFacture(rs.getInt("id_ligne_facture"), rs.getInt("id_facture"),
                                rs.getInt("id_ligne_bl"), rs.getInt("quantite_facturee"),
                                rs.getBigDecimal("prix_unitaire_ht"), rs.getBigDecimal("taux_tva"));
                        l.setReference(rs.getString("reference"));
                        l.setDesignation(rs.getString("designation"));
                        l.setBlNumero(rs.getString("bl_numero"));
                        f.getLignes().add(l);
                    }
                }
            }
        }
        f.setReglements(new ReglementDAO().listerParFacture(id));
        return f;
    }

    // Lignes de BL (BL emis d'une commande) pas encore facturees, avec leur prix
    private List<LigneBL> lignesAFacturer(Connection cn, int idCommande) throws SQLException {
        String sql = "SELECT b.id_bl, b.numero AS bl_numero, lb.id_ligne_bl, lb.id_ligne_commande, lb.quantite_livree, "
                + "p.reference, p.designation, lc.prix_unitaire_ht, lc.taux_tva "
                + "FROM bon_livraison b JOIN ligne_bl lb ON lb.id_bl = b.id_bl "
                + "JOIN ligne_commande lc ON lc.id_ligne = lb.id_ligne_commande "
                + "JOIN produit p ON p.id_produit = lc.id_produit "
                + "WHERE b.id_commande = ? AND b.statut = 'EMIS' AND NOT EXISTS ("
                + "SELECT 1 FROM ligne_facture lf JOIN facture f ON f.id_facture = lf.id_facture "
                + "WHERE lf.id_ligne_bl = lb.id_ligne_bl AND f.statut <> 'ANNULEE') "
                + "ORDER BY b.id_bl, lb.id_ligne_bl";
        List<LigneBL> liste = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LigneBL l = new LigneBL(rs.getInt("id_ligne_bl"), rs.getInt("id_bl"),
                            rs.getInt("id_ligne_commande"), rs.getInt("quantite_livree"));
                    l.setBlNumero(rs.getString("bl_numero"));
                    l.setReference(rs.getString("reference"));
                    l.setDesignation(rs.getString("designation"));
                    l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                    l.setTauxTva(rs.getBigDecimal("taux_tva"));
                    liste.add(l);
                }
            }
        }
        return liste;
    }

    /** BL qui ont encore des quantites a facturer (avec leurs lignes a facturer). */
    public List<BonLivraison> blsAFacturer(int idCommande) throws SQLException {
        Map<Integer, BonLivraison> parBl = new LinkedHashMap<>();
        try (Connection cn = DBConnection.getConnection()) {
            for (LigneBL l : lignesAFacturer(cn, idCommande)) {
                BonLivraison b = parBl.get(l.getIdBl());
                if (b == null) {
                    b = new BonLivraison();
                    b.setIdBl(l.getIdBl());
                    b.setNumero(l.getBlNumero());
                    parBl.put(l.getIdBl(), b);
                }
                b.getLignes().add(l);
            }
        }
        return new ArrayList<>(parBl.values());
    }

    /** Cree une facture a partir des BL choisis. Retourne l'id de la facture. */
    public int creer(int idCommande, List<Integer> idBls, int idUtilisateur) throws SQLException, GestionException {
        if (idBls == null || idBls.isEmpty()) {
            throw new GestionException("Choisissez au moins un bon de livraison à facturer.");
        }
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                // On verrouille la commande : deux factures ne peuvent pas etre creees en meme temps pour elle
                String statut = null;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT statut FROM commande WITH (UPDLOCK) WHERE id_commande = ?")) {
                    ps.setInt(1, idCommande);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            statut = rs.getString(1);
                        }
                    }
                }
                if (statut == null) {
                    throw new GestionException("Commande introuvable.");
                }
                if (statut.equals("BROUILLON") || statut.equals("ANNULEE")) {
                    throw new GestionException("Cette commande ne peut pas être facturée.");
                }

                // Lignes non facturees des BL choisis (une ligne deja facturee n'apparait plus : pas de double facturation)
                List<LigneBL> lignes = new ArrayList<>();
                for (LigneBL l : lignesAFacturer(cn, idCommande)) {
                    if (idBls.contains(l.getIdBl())) {
                        lignes.add(l);
                    }
                }
                if (lignes.isEmpty()) {
                    throw new GestionException("Rien à facturer : ces bons de livraison sont déjà facturés.");
                }

                // Totaux calcules ligne par ligne
                BigDecimal ht = BigDecimal.ZERO;
                BigDecimal tva = BigDecimal.ZERO;
                for (LigneBL l : lignes) {
                    ht = ht.add(l.getMontantHt());
                    tva = tva.add(l.getMontantTva());
                }
                BigDecimal ttc = ht.add(tva);

                int idFacture;
                String sqlFacture = "INSERT INTO facture(numero, date_facture, montant_ht, montant_tva, montant_ttc, statut, id_commande) "
                        + "VALUES (?, ?, ?, ?, ?, 'NON_REGLEE', ?)";
                try (PreparedStatement ps = cn.prepareStatement(sqlFacture, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, "TMP" + System.nanoTime());
                    ps.setDate(2, java.sql.Date.valueOf(LocalDate.now()));
                    ps.setBigDecimal(3, ht);
                    ps.setBigDecimal(4, tva);
                    ps.setBigDecimal(5, ttc);
                    ps.setInt(6, idCommande);
                    ps.executeUpdate();
                    try (ResultSet cles = ps.getGeneratedKeys()) {
                        cles.next();
                        idFacture = cles.getInt(1);
                    }
                }
                String numero = Util.numero("FAC", idFacture);
                try (PreparedStatement ps = cn.prepareStatement("UPDATE facture SET numero = ? WHERE id_facture = ?")) {
                    ps.setString(1, numero);
                    ps.setInt(2, idFacture);
                    ps.executeUpdate();
                }
                for (LigneBL l : lignes) {
                    try (PreparedStatement ps = cn.prepareStatement(
                            "INSERT INTO ligne_facture(id_facture, id_ligne_bl, quantite_facturee, prix_unitaire_ht, taux_tva) "
                            + "VALUES (?,?,?,?,?)")) {
                        ps.setInt(1, idFacture);
                        ps.setInt(2, l.getIdLigneBl());
                        ps.setInt(3, l.getQuantiteLivree());
                        ps.setBigDecimal(4, l.getPrixUnitaireHt());
                        ps.setBigDecimal(5, l.getTauxTva());
                        ps.executeUpdate();
                    }
                }
                HistoriqueDAO.ajouter(cn, idUtilisateur, "FACTURE_CREATION",
                        "Création de la facture " + numero + " (" + Util.money(ttc) + " DT TTC)");
                cn.commit();
                return idFacture;
            } catch (SQLException | GestionException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    /** Annulation possible seulement si aucun reglement n'a ete enregistre. */
    public void annuler(int idFacture, int idUtilisateur) throws SQLException, GestionException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                String statut = null;
                String numero = null;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT statut, numero FROM facture WITH (UPDLOCK) WHERE id_facture = ?")) {
                    ps.setInt(1, idFacture);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            statut = rs.getString(1);
                            numero = rs.getString(2);
                        }
                    }
                }
                if (statut == null) {
                    throw new GestionException("Facture introuvable.");
                }
                if (statut.equals("ANNULEE")) {
                    throw new GestionException("Cette facture est déjà annulée.");
                }
                try (PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM reglement WHERE id_facture = ?")) {
                    ps.setInt(1, idFacture);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) {
                            throw new GestionException("Impossible d'annuler une facture qui a déjà des règlements.");
                        }
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement("UPDATE facture SET statut = 'ANNULEE' WHERE id_facture = ?")) {
                    ps.setInt(1, idFacture);
                    ps.executeUpdate();
                }
                HistoriqueDAO.ajouter(cn, idUtilisateur, "FACTURE_ANNULATION", "Annulation de la facture " + numero);
                cn.commit();
            } catch (SQLException | GestionException e) {
                cn.rollback();
                throw e;
            }
        }
    }
}
