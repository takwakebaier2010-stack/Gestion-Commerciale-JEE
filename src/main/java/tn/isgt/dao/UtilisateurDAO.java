package tn.isgt.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import tn.isgt.model.Utilisateur;
import tn.isgt.util.DBConnection;
import tn.isgt.util.GestionException;
import tn.isgt.util.Util;

public class UtilisateurDAO {

    private Utilisateur lire(ResultSet rs) throws SQLException {
        return new Utilisateur(rs.getInt("id_utilisateur"), rs.getString("nom"), rs.getString("prenom"),
                rs.getString("email"), rs.getString("mot_de_passe"), rs.getString("role"), rs.getBoolean("actif"));
    }

    /** Verifie l'email et le mot de passe. Retourne l'utilisateur, ou null si les informations sont fausses. */
    public Utilisateur authentifier(String email, String motDePasse) throws SQLException {
        String sql = "SELECT * FROM utilisateur WHERE email = ? AND mot_de_passe = ? AND actif = 1";
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, Util.hash(motDePasse));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return lire(rs);
                }
            }
        }
        return null;
    }

    public List<Utilisateur> lister() throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM utilisateur ORDER BY nom, prenom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(lire(rs));
            }
        }
        return liste;
    }

    public Utilisateur trouver(int id) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM utilisateur WHERE id_utilisateur = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return lire(rs);
                }
            }
        }
        return null;
    }

    private boolean emailExiste(Connection cn, String email, int idExclu) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT COUNT(*) FROM utilisateur WHERE email = ? AND id_utilisateur <> ?")) {
            ps.setString(1, email);
            ps.setInt(2, idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** Ajoute (id = 0) ou modifie un utilisateur. Pour une modification, un mot de passe vide = inchange. */
    public void enregistrer(Utilisateur u, String motDePasseClair) throws SQLException, GestionException {
        try (Connection cn = DBConnection.getConnection()) {
            if (emailExiste(cn, u.getEmail(), u.getIdUtilisateur())) {
                throw new GestionException("Cet email est déjà utilisé par un autre compte.");
            }
            if (u.getIdUtilisateur() == 0) {
                String sql = "INSERT INTO utilisateur(nom, prenom, email, mot_de_passe, role, actif) VALUES (?,?,?,?,?,?)";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, u.getNom());
                    ps.setString(2, u.getPrenom());
                    ps.setString(3, u.getEmail());
                    ps.setString(4, Util.hash(motDePasseClair));
                    ps.setString(5, u.getRole());
                    ps.setBoolean(6, u.isActif());
                    ps.executeUpdate();
                }
            } else {
                boolean changerMdp = motDePasseClair != null && !motDePasseClair.isEmpty();
                String sql = "UPDATE utilisateur SET nom=?, prenom=?, email=?, role=?, actif=?"
                        + (changerMdp ? ", mot_de_passe=?" : "") + " WHERE id_utilisateur=?";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, u.getNom());
                    ps.setString(2, u.getPrenom());
                    ps.setString(3, u.getEmail());
                    ps.setString(4, u.getRole());
                    ps.setBoolean(5, u.isActif());
                    int i = 6;
                    if (changerMdp) {
                        ps.setString(i++, Util.hash(motDePasseClair));
                    }
                    ps.setInt(i, u.getIdUtilisateur());
                    ps.executeUpdate();
                }
            }
        }
    }

    public void changerActif(int id, boolean actif) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("UPDATE utilisateur SET actif = ? WHERE id_utilisateur = ?")) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }
}
