package tn.isgt.dao;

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
import tn.isgt.model.LigneBL;
import tn.isgt.util.DBConnection;
import tn.isgt.util.GestionException;
import tn.isgt.util.Util;

/** Bons de livraison : creation (livraison partielle possible), consultation, annulation. */
public class BonLivraisonDAO {

    private BonLivraison lire(ResultSet rs) throws SQLException {
        BonLivraison b = new BonLivraison(rs.getInt("id_bl"), rs.getString("numero"),
                rs.getDate("date_bl").toLocalDate(), rs.getString("statut"), rs.getInt("id_commande"));
        b.setCommandeNumero(rs.getString("cmd_numero"));
        b.setClientNom(rs.getString("raison_sociale"));
        return b;
    }

    private static final String SELECT_BL = "SELECT b.*, c.numero AS cmd_numero, cl.raison_sociale "
            + "FROM bon_livraison b JOIN commande c ON c.id_commande = b.id_commande "
            + "JOIN client cl ON cl.id_client = c.id_client ";

    /** Liste / recherche des BL. idCommande = 0 : toutes les commandes. */
    public List<BonLivraison> lister(String numero, String client, String statut, int idCommande) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BL + "WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (numero != null && !numero.isEmpty()) {
            sql.append(" AND b.numero LIKE ?");
            params.add("%" + numero + "%");
        }
        if (client != null && !client.isEmpty()) {
            sql.append(" AND cl.raison_sociale LIKE ?");
            params.add("%" + client + "%");
        }
        if (statut != null && !statut.isEmpty()) {
            sql.append(" AND b.statut = ?");
            params.add(statut);
        }
        if (idCommande > 0) {
            sql.append(" AND b.id_commande = ?");
            params.add(idCommande);
        }
        sql.append(" ORDER BY b.date_bl DESC, b.id_bl DESC");

        List<BonLivraison> liste = new ArrayList<>();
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

    /** BL complet avec ses lignes. */
    public BonLivraison trouver(int id) throws SQLException {
        try (Connection cn = DBConnection.getConnection()) {
            BonLivraison b = null;
            try (PreparedStatement ps = cn.prepareStatement(SELECT_BL + "WHERE b.id_bl = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        b = lire(rs);
                    }
                }
            }
            if (b == null) {
                return null;
            }
            String sql = "SELECT lb.*, p.reference, p.designation, lc.prix_unitaire_ht, lc.taux_tva, lc.quantite AS qte_cmd "
                    + "FROM ligne_bl lb JOIN ligne_commande lc ON lc.id_ligne = lb.id_ligne_commande "
                    + "JOIN produit p ON p.id_produit = lc.id_produit WHERE lb.id_bl = ? ORDER BY lb.id_ligne_bl";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LigneBL l = new LigneBL(rs.getInt("id_ligne_bl"), rs.getInt("id_bl"),
                                rs.getInt("id_ligne_commande"), rs.getInt("quantite_livree"));
                        l.setReference(rs.getString("reference"));
                        l.setDesignation(rs.getString("designation"));
                        l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                        l.setTauxTva(rs.getBigDecimal("taux_tva"));
                        l.setQuantiteCommandee(rs.getInt("qte_cmd"));
                        b.getLignes().add(l);
                    }
                }
            }
            return b;
        }
    }

    /**
     * Cree un BL pour une commande.
     * quantites : id de la ligne de commande -> quantite livree maintenant.
     * Tout se fait dans UNE transaction : BL, lignes, stock et statut de la commande
     * sont valides ensemble, ou annules ensemble en cas de probleme.
     */
    public int creer(int idCommande, Map<Integer, Integer> quantites, int idUtilisateur)
            throws SQLException, GestionException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                // 1) On verrouille la commande et on verifie son statut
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
                if (!statut.equals("VALIDEE") && !statut.equals("PARTIELLEMENT_LIVREE")) {
                    throw new GestionException("On ne peut livrer qu'une commande validée ou partiellement livrée.");
                }

                // 2) On controle chaque quantite saisie (reste a livrer et stock)
                String sqlReste = "SELECT lc.quantite - ISNULL((SELECT SUM(lb.quantite_livree) FROM ligne_bl lb "
                        + "JOIN bon_livraison b ON b.id_bl = lb.id_bl WHERE lb.id_ligne_commande = lc.id_ligne "
                        + "AND b.statut = 'EMIS'), 0) AS reste, p.id_produit, p.quantite_stock, p.designation "
                        + "FROM ligne_commande lc JOIN produit p WITH (UPDLOCK) ON p.id_produit = lc.id_produit "
                        + "WHERE lc.id_ligne = ? AND lc.id_commande = ?";
                Map<Integer, Integer> aLivrer = new LinkedHashMap<>();   // id ligne commande -> quantite
                Map<Integer, Integer> produits = new LinkedHashMap<>();  // id ligne commande -> id produit
                for (Map.Entry<Integer, Integer> e : quantites.entrySet()) {
                    int idLigne = e.getKey();
                    int qte = e.getValue();
                    if (qte < 0) {
                        throw new GestionException("Une quantité à livrer ne peut pas être négative.");
                    }
                    if (qte == 0) {
                        continue;
                    }
                    try (PreparedStatement ps = cn.prepareStatement(sqlReste)) {
                        ps.setInt(1, idLigne);
                        ps.setInt(2, idCommande);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new GestionException("Ligne de commande introuvable.");
                            }
                            String nom = rs.getString("designation");
                            if (qte > rs.getInt("reste")) {
                                throw new GestionException("Livraison refusée pour « " + nom + " » : " + qte
                                        + " demandé(s) mais il ne reste que " + rs.getInt("reste") + " à livrer.");
                            }
                            if (qte > rs.getInt("quantite_stock")) {
                                throw new GestionException("Stock insuffisant pour « " + nom + " » : "
                                        + rs.getInt("quantite_stock") + " en stock.");
                            }
                            aLivrer.put(idLigne, qte);
                            produits.put(idLigne, rs.getInt("id_produit"));
                        }
                    }
                }
                if (aLivrer.isEmpty()) {
                    throw new GestionException("Saisissez au moins une quantité à livrer.");
                }

                // 3) Creation du BL
                int idBl;
                String sqlBl = "INSERT INTO bon_livraison(numero, date_bl, statut, id_commande) VALUES (?, ?, 'EMIS', ?)";
                try (PreparedStatement ps = cn.prepareStatement(sqlBl, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, "TMP" + System.nanoTime());
                    ps.setDate(2, java.sql.Date.valueOf(LocalDate.now()));
                    ps.setInt(3, idCommande);
                    ps.executeUpdate();
                    try (ResultSet cles = ps.getGeneratedKeys()) {
                        cles.next();
                        idBl = cles.getInt(1);
                    }
                }
                String numero = Util.numero("BL", idBl);
                try (PreparedStatement ps = cn.prepareStatement("UPDATE bon_livraison SET numero = ? WHERE id_bl = ?")) {
                    ps.setString(1, numero);
                    ps.setInt(2, idBl);
                    ps.executeUpdate();
                }

                // 4) Lignes du BL + diminution du stock
                for (Map.Entry<Integer, Integer> e : aLivrer.entrySet()) {
                    try (PreparedStatement ps = cn.prepareStatement(
                            "INSERT INTO ligne_bl(id_bl, id_ligne_commande, quantite_livree) VALUES (?,?,?)")) {
                        ps.setInt(1, idBl);
                        ps.setInt(2, e.getKey());
                        ps.setInt(3, e.getValue());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = cn.prepareStatement(
                            "UPDATE produit SET quantite_stock = quantite_stock - ? WHERE id_produit = ?")) {
                        ps.setInt(1, e.getValue());
                        ps.setInt(2, produits.get(e.getKey()));
                        ps.executeUpdate();
                    }
                }

                // 5) Statut de la commande + historique
                CommandeDAO.recalculerStatut(cn, idCommande);
                HistoriqueDAO.ajouter(cn, idUtilisateur, "BL_CREATION", "Création du bon de livraison " + numero);
                cn.commit();
                return idBl;
            } catch (SQLException | GestionException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    /** Annule un BL (on ne le supprime pas) : le stock est remis et le statut de la commande recalcule. */
    public void annuler(int idBl, int idUtilisateur) throws SQLException, GestionException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                String statut = null;
                int idCommande = 0;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT statut, id_commande FROM bon_livraison WITH (UPDLOCK) WHERE id_bl = ?")) {
                    ps.setInt(1, idBl);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            statut = rs.getString(1);
                            idCommande = rs.getInt(2);
                        }
                    }
                }
                if (statut == null) {
                    throw new GestionException("Bon de livraison introuvable.");
                }
                if (!statut.equals("EMIS")) {
                    throw new GestionException("Ce bon de livraison est déjà annulé.");
                }
                // Interdit si une facture (non annulee) utilise deja ce BL
                String sqlFacture = "SELECT COUNT(*) FROM ligne_facture lf JOIN facture f ON f.id_facture = lf.id_facture "
                        + "JOIN ligne_bl lb ON lb.id_ligne_bl = lf.id_ligne_bl WHERE lb.id_bl = ? AND f.statut <> 'ANNULEE'";
                try (PreparedStatement ps = cn.prepareStatement(sqlFacture)) {
                    ps.setInt(1, idBl);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) {
                            throw new GestionException("Ce bon de livraison est déjà facturé : annulez d'abord la facture.");
                        }
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement("UPDATE bon_livraison SET statut = 'ANNULE' WHERE id_bl = ?")) {
                    ps.setInt(1, idBl);
                    ps.executeUpdate();
                }
                // On remet les quantites en stock
                String sqlStock = "UPDATE p SET p.quantite_stock = p.quantite_stock + lb.quantite_livree "
                        + "FROM produit p JOIN ligne_commande lc ON lc.id_produit = p.id_produit "
                        + "JOIN ligne_bl lb ON lb.id_ligne_commande = lc.id_ligne WHERE lb.id_bl = ?";
                try (PreparedStatement ps = cn.prepareStatement(sqlStock)) {
                    ps.setInt(1, idBl);
                    ps.executeUpdate();
                }
                CommandeDAO.recalculerStatut(cn, idCommande);
                HistoriqueDAO.ajouter(cn, idUtilisateur, "BL_ANNULATION", "Annulation du bon de livraison n° " + idBl);
                cn.commit();
            } catch (SQLException | GestionException e) {
                cn.rollback();
                throw e;
            }
        }
    }
}
