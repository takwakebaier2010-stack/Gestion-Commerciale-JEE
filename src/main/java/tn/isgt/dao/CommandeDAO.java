package tn.isgt.dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import tn.isgt.model.Commande;
import tn.isgt.model.LigneCommande;
import tn.isgt.util.DBConnection;
import tn.isgt.util.GestionException;
import tn.isgt.util.Util;

/** Acces aux commandes et a leurs lignes + regles de gestion des commandes. */
public class CommandeDAO {

    // Montants calcules directement en SQL (utiles pour les listes)
    private static final String SQL_HT = "ISNULL((SELECT SUM(lc.quantite * lc.prix_unitaire_ht) "
            + "FROM ligne_commande lc WHERE lc.id_commande = c.id_commande), 0)";
    private static final String SQL_TVA = "ISNULL((SELECT SUM(ROUND(lc.quantite * lc.prix_unitaire_ht * lc.taux_tva / 100, 3)) "
            + "FROM ligne_commande lc WHERE lc.id_commande = c.id_commande), 0)";

    private static final String SELECT_ENTETE = "SELECT c.id_commande, c.numero, c.date_commande, c.statut, c.id_client, "
            + "c.id_utilisateur, cl.raison_sociale, u.prenom + ' ' + u.nom AS utilisateur, "
            + SQL_HT + " AS ht, " + SQL_TVA + " AS tva "
            + "FROM commande c JOIN client cl ON cl.id_client = c.id_client "
            + "JOIN utilisateur u ON u.id_utilisateur = c.id_utilisateur ";

    private Commande lireEntete(ResultSet rs) throws SQLException {
        Commande c = new Commande(rs.getInt("id_commande"), rs.getString("numero"),
                rs.getDate("date_commande").toLocalDate(), rs.getString("statut"),
                rs.getInt("id_client"), rs.getInt("id_utilisateur"));
        c.setClientNom(rs.getString("raison_sociale"));
        c.setUtilisateurNom(rs.getString("utilisateur"));
        c.setMontantHt(rs.getBigDecimal("ht").setScale(3, RoundingMode.HALF_UP));
        c.setMontantTva(rs.getBigDecimal("tva").setScale(3, RoundingMode.HALF_UP));
        return c;
    }

    /** Recherche des commandes par client (nom), statut et periode. idClient = 0 : pas de filtre. */
    public List<Commande> lister(String client, String statut, LocalDate du, LocalDate au, int idClient)
            throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_ENTETE + "WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (client != null && !client.isEmpty()) {
            sql.append(" AND cl.raison_sociale LIKE ?");
            params.add("%" + client + "%");
        }
        if (statut != null && !statut.isEmpty()) {
            sql.append(" AND c.statut = ?");
            params.add(statut);
        }
        if (du != null) {
            sql.append(" AND c.date_commande >= ?");
            params.add(java.sql.Date.valueOf(du));
        }
        if (au != null) {
            sql.append(" AND c.date_commande <= ?");
            params.add(java.sql.Date.valueOf(au));
        }
        if (idClient > 0) {
            sql.append(" AND c.id_client = ?");
            params.add(idClient);
        }
        sql.append(" ORDER BY c.date_commande DESC, c.id_commande DESC");

        List<Commande> liste = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(lireEntete(rs));
                }
            }
        }
        return liste;
    }

    /** Commande complete : entete, lignes (avec quantites livrees) et suivi (reste a livrer / facturer / payer). */
    public Commande trouver(int id) throws SQLException {
        try (Connection cn = DBConnection.getConnection()) {
            Commande c = null;
            try (PreparedStatement ps = cn.prepareStatement(SELECT_ENTETE + "WHERE c.id_commande = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        c = lireEntete(rs);
                    }
                }
            }
            if (c == null) {
                return null;
            }

            // Lignes avec la quantite deja livree (BL emis seulement)
            String sqlLignes = "SELECT lc.*, p.reference, p.designation, p.quantite_stock, "
                    + "ISNULL((SELECT SUM(lb.quantite_livree) FROM ligne_bl lb JOIN bon_livraison b ON b.id_bl = lb.id_bl "
                    + "WHERE lb.id_ligne_commande = lc.id_ligne AND b.statut = 'EMIS'), 0) AS livree "
                    + "FROM ligne_commande lc JOIN produit p ON p.id_produit = lc.id_produit "
                    + "WHERE lc.id_commande = ? ORDER BY lc.id_ligne";
            try (PreparedStatement ps = cn.prepareStatement(sqlLignes)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LigneCommande l = new LigneCommande(rs.getInt("id_ligne"), rs.getInt("id_commande"),
                                rs.getInt("id_produit"), rs.getInt("quantite"),
                                rs.getBigDecimal("prix_unitaire_ht"), rs.getBigDecimal("taux_tva"));
                        l.setReference(rs.getString("reference"));
                        l.setDesignation(rs.getString("designation"));
                        l.setQuantiteLivree(rs.getInt("livree"));
                        l.setStock(rs.getInt("quantite_stock"));
                        c.getLignes().add(l);
                        c.setResteALivrer(c.getResteALivrer() + l.getResteALivrer());
                    }
                }
            }

            // Reste a facturer : quantites livrees (BL emis) qui ne sont dans aucune facture non annulee
            String sqlFacturer = "SELECT ISNULL(SUM(lb.quantite_livree), 0) "
                    + "FROM ligne_bl lb JOIN bon_livraison b ON b.id_bl = lb.id_bl "
                    + "WHERE b.id_commande = ? AND b.statut = 'EMIS' AND NOT EXISTS ("
                    + "SELECT 1 FROM ligne_facture lf JOIN facture f ON f.id_facture = lf.id_facture "
                    + "WHERE lf.id_ligne_bl = lb.id_ligne_bl AND f.statut <> 'ANNULEE')";
            try (PreparedStatement ps = cn.prepareStatement(sqlFacturer)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    c.setResteAFacturer(rs.getInt(1));
                }
            }

            // Reste a payer : somme (TTC - reglements) des factures non annulees
            String sqlPayer = "SELECT ISNULL(SUM(t.reste), 0) FROM ("
                    + "SELECT f.montant_ttc - ISNULL((SELECT SUM(r.montant) FROM reglement r "
                    + "WHERE r.id_facture = f.id_facture), 0) AS reste "
                    + "FROM facture f WHERE f.id_commande = ? AND f.statut <> 'ANNULEE') t";
            try (PreparedStatement ps = cn.prepareStatement(sqlPayer)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    c.setResteAPayer(rs.getBigDecimal(1));
                }
            }
            return c;
        }
    }

    /** Cree une commande en brouillon et retourne son id. */
    public int creer(int idClient, LocalDate date, int idUtilisateur) throws SQLException, GestionException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement("SELECT actif FROM client WHERE id_client = ?")) {
                    ps.setInt(1, idClient);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new GestionException("Client introuvable.");
                        }
                        if (!rs.getBoolean(1)) {
                            throw new GestionException("Ce client est désactivé : impossible de créer une commande.");
                        }
                    }
                }
                int id;
                String sql = "INSERT INTO commande(numero, date_commande, statut, id_client, id_utilisateur) "
                        + "VALUES (?, ?, 'BROUILLON', ?, ?)";
                try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, "TMP" + System.nanoTime());   // numero provisoire
                    ps.setDate(2, java.sql.Date.valueOf(date));
                    ps.setInt(3, idClient);
                    ps.setInt(4, idUtilisateur);
                    ps.executeUpdate();
                    try (ResultSet cles = ps.getGeneratedKeys()) {
                        cles.next();
                        id = cles.getInt(1);
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement("UPDATE commande SET numero = ? WHERE id_commande = ?")) {
                    ps.setString(1, Util.numero("CMD", id));
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
                HistoriqueDAO.ajouter(cn, idUtilisateur, "COMMANDE_CREATION", "Création de la commande " + Util.numero("CMD", id));
                cn.commit();
                return id;
            } catch (SQLException | GestionException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    // Lit le statut d'une commande (null si elle n'existe pas)
    private String lireStatut(Connection cn, int idCommande) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT statut FROM commande WHERE id_commande = ?")) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private void verifierBrouillon(Connection cn, int idCommande) throws SQLException, GestionException {
        String statut = lireStatut(cn, idCommande);
        if (statut == null) {
            throw new GestionException("Commande introuvable.");
        }
        if (!statut.equals("BROUILLON")) {
            throw new GestionException("Seule une commande en brouillon peut être modifiée.");
        }
    }

    /** Ajoute une ligne. Si le produit est deja dans la commande, on augmente la quantite. prix = null : prix du produit. */
    public void ajouterLigne(int idCommande, int idProduit, int quantite, BigDecimal prix)
            throws SQLException, GestionException {
        if (quantite <= 0) {
            throw new GestionException("La quantité doit être strictement positive.");
        }
        if (prix != null && prix.signum() < 0) {
            throw new GestionException("Le prix ne peut pas être négatif.");
        }
        try (Connection cn = DBConnection.getConnection()) {
            verifierBrouillon(cn, idCommande);

            BigDecimal prixProduit;
            BigDecimal tva;
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT prix_ht, taux_tva, actif FROM produit WHERE id_produit = ?")) {
                ps.setInt(1, idProduit);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !rs.getBoolean("actif")) {
                        throw new GestionException("Produit introuvable ou désactivé.");
                    }
                    prixProduit = rs.getBigDecimal("prix_ht");
                    tva = rs.getBigDecimal("taux_tva");
                }
            }
            BigDecimal prixAppliques = (prix != null) ? prix : prixProduit;

            int idLigneExistante = 0;
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_ligne FROM ligne_commande WHERE id_commande = ? AND id_produit = ?")) {
                ps.setInt(1, idCommande);
                ps.setInt(2, idProduit);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        idLigneExistante = rs.getInt(1);
                    }
                }
            }
            if (idLigneExistante > 0) {
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE ligne_commande SET quantite = quantite + ?, prix_unitaire_ht = ? WHERE id_ligne = ?")) {
                    ps.setInt(1, quantite);
                    ps.setBigDecimal(2, prixAppliques);
                    ps.setInt(3, idLigneExistante);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO ligne_commande(id_commande, id_produit, quantite, prix_unitaire_ht, taux_tva) "
                        + "VALUES (?,?,?,?,?)")) {
                    ps.setInt(1, idCommande);
                    ps.setInt(2, idProduit);
                    ps.setInt(3, quantite);
                    ps.setBigDecimal(4, prixAppliques);
                    ps.setBigDecimal(5, tva);
                    ps.executeUpdate();
                }
            }
        }
    }

    public void modifierQuantiteLigne(int idCommande, int idLigne, int quantite) throws SQLException, GestionException {
        if (quantite <= 0) {
            throw new GestionException("La quantité doit être strictement positive.");
        }
        try (Connection cn = DBConnection.getConnection()) {
            verifierBrouillon(cn, idCommande);
            try (PreparedStatement ps = cn.prepareStatement(
                    "UPDATE ligne_commande SET quantite = ? WHERE id_ligne = ? AND id_commande = ?")) {
                ps.setInt(1, quantite);
                ps.setInt(2, idLigne);
                ps.setInt(3, idCommande);
                ps.executeUpdate();
            }
        }
    }

    public void supprimerLigne(int idCommande, int idLigne) throws SQLException, GestionException {
        try (Connection cn = DBConnection.getConnection()) {
            verifierBrouillon(cn, idCommande);
            try (PreparedStatement ps = cn.prepareStatement(
                    "DELETE FROM ligne_commande WHERE id_ligne = ? AND id_commande = ?")) {
                ps.setInt(1, idLigne);
                ps.setInt(2, idCommande);
                ps.executeUpdate();
            }
        }
    }

    /** Passe la commande de BROUILLON a VALIDEE apres controle des donnees. */
    public void valider(int idCommande, int idUtilisateur) throws SQLException, GestionException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                verifierBrouillon(cn, idCommande);

                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT cl.actif FROM commande c JOIN client cl ON cl.id_client = c.id_client WHERE c.id_commande = ?")) {
                    ps.setInt(1, idCommande);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (!rs.getBoolean(1)) {
                            throw new GestionException("Le client de cette commande est désactivé.");
                        }
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT COUNT(*) AS nb, "
                        + "SUM(CASE WHEN quantite <= 0 OR prix_unitaire_ht < 0 THEN 1 ELSE 0 END) AS invalides "
                        + "FROM ligne_commande WHERE id_commande = ?")) {
                    ps.setInt(1, idCommande);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt("nb") == 0) {
                            throw new GestionException("Impossible de valider : la commande ne contient aucune ligne.");
                        }
                        if (rs.getInt("invalides") > 0) {
                            throw new GestionException("Impossible de valider : une ligne a une quantité ou un prix incohérent.");
                        }
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE commande SET statut = 'VALIDEE' WHERE id_commande = ?")) {
                    ps.setInt(1, idCommande);
                    ps.executeUpdate();
                }
                HistoriqueDAO.ajouter(cn, idUtilisateur, "COMMANDE_VALIDATION", "Validation de la commande n° " + idCommande);
                cn.commit();
            } catch (SQLException | GestionException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    /** Annulation possible tant qu'aucun bon de livraison n'a ete emis. */
    public void annuler(int idCommande, int idUtilisateur) throws SQLException, GestionException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                String statut = lireStatut(cn, idCommande);
                if (statut == null) {
                    throw new GestionException("Commande introuvable.");
                }
                if (!statut.equals("BROUILLON") && !statut.equals("VALIDEE")) {
                    throw new GestionException("Cette commande ne peut plus être annulée (livraison déjà commencée ou commande déjà annulée).");
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT COUNT(*) FROM bon_livraison WHERE id_commande = ? AND statut = 'EMIS'")) {
                    ps.setInt(1, idCommande);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) {
                            throw new GestionException("Des bons de livraison existent pour cette commande.");
                        }
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE commande SET statut = 'ANNULEE' WHERE id_commande = ?")) {
                    ps.setInt(1, idCommande);
                    ps.executeUpdate();
                }
                HistoriqueDAO.ajouter(cn, idUtilisateur, "COMMANDE_ANNULATION", "Annulation de la commande n° " + idCommande);
                cn.commit();
            } catch (SQLException | GestionException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    /** Un brouillon n'est pas un document emis : on peut le supprimer. */
    public void supprimerBrouillon(int idCommande, int idUtilisateur) throws SQLException, GestionException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                verifierBrouillon(cn, idCommande);
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM ligne_commande WHERE id_commande = ?")) {
                    ps.setInt(1, idCommande);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM commande WHERE id_commande = ?")) {
                    ps.setInt(1, idCommande);
                    ps.executeUpdate();
                }
                HistoriqueDAO.ajouter(cn, idUtilisateur, "COMMANDE_SUPPRESSION", "Suppression du brouillon n° " + idCommande);
                cn.commit();
            } catch (SQLException | GestionException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    /**
     * Recalcule le statut d'une commande selon les quantites livrees :
     * rien livre = VALIDEE, livraison incomplete = PARTIELLEMENT_LIVREE, tout livre = LIVREE.
     * Utilise la connexion de l'appelant pour rester dans la meme transaction.
     */
    public static void recalculerStatut(Connection cn, int idCommande) throws SQLException {
        String sql = "SELECT c.statut, "
                + "(SELECT ISNULL(SUM(quantite), 0) FROM ligne_commande WHERE id_commande = c.id_commande) AS commande, "
                + "(SELECT ISNULL(SUM(lb.quantite_livree), 0) FROM ligne_bl lb "
                + " JOIN bon_livraison b ON b.id_bl = lb.id_bl WHERE b.id_commande = c.id_commande AND b.statut = 'EMIS') AS livre "
                + "FROM commande c WHERE c.id_commande = ?";
        String ancien;
        int commande;
        int livre;
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                ancien = rs.getString("statut");
                commande = rs.getInt("commande");
                livre = rs.getInt("livre");
            }
        }
        if (ancien.equals("ANNULEE") || ancien.equals("BROUILLON")) {
            return;
        }
        String nouveau;
        if (livre == 0) {
            nouveau = "VALIDEE";
        } else if (livre < commande) {
            nouveau = "PARTIELLEMENT_LIVREE";
        } else {
            nouveau = "LIVREE";
        }
        try (PreparedStatement ps = cn.prepareStatement("UPDATE commande SET statut = ? WHERE id_commande = ?")) {
            ps.setString(1, nouveau);
            ps.setInt(2, idCommande);
            ps.executeUpdate();
        }
    }
}
