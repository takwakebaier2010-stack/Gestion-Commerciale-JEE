package tn.isgt.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Petites fonctions utiles utilisees par les servlets, les DAO et les JSP.
 */
public class Util {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMAT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ---------- Affichage ----------

    /** Protege le texte avant de l'afficher dans une page HTML (evite les failles XSS). */
    public static String h(Object o) {
        if (o == null) {
            return "";
        }
        String s = o.toString();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&': sb.append("&amp;"); break;
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#39;"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Montant avec 3 decimales et separateur d'espace : 1 234,500 */
    public static String money(BigDecimal m) {
        if (m == null) {
            m = BigDecimal.ZERO;
        }
        DecimalFormatSymbols symboles = new DecimalFormatSymbols();
        symboles.setGroupingSeparator(' ');
        symboles.setDecimalSeparator(',');
        return new DecimalFormat("#,##0.000", symboles).format(m);
    }

    public static String date(LocalDate d) {
        return d == null ? "" : d.format(FORMAT_DATE);
    }

    public static String dateHeure(LocalDateTime d) {
        return d == null ? "" : d.format(FORMAT_DATE_HEURE);
    }

    // ---------- Statuts : libelle + couleur du badge ----------

    public static String libelleStatut(String statut) {
        if (statut == null) {
            return "";
        }
        switch (statut) {
            case "BROUILLON": return "Brouillon";
            case "VALIDEE": return "Validée";
            case "PARTIELLEMENT_LIVREE": return "Partiellement livrée";
            case "LIVREE": return "Livrée";
            case "ANNULEE": return "Annulée";
            case "EMIS": return "Émis";
            case "ANNULE": return "Annulé";
            case "NON_REGLEE": return "Non réglée";
            case "PARTIELLEMENT_REGLEE": return "Partiellement réglée";
            case "REGLEE": return "Réglée";
            default: return statut;
        }
    }

    private static String classeStatut(String statut) {
        switch (statut) {
            case "BROUILLON": return "gris";
            case "VALIDEE": case "EMIS": return "bleu";
            case "PARTIELLEMENT_LIVREE": case "PARTIELLEMENT_REGLEE": return "orange";
            case "LIVREE": case "REGLEE": return "vert";
            case "ANNULEE": case "ANNULE": case "NON_REGLEE": return "rouge";
            default: return "gris";
        }
    }

    /** Petite pastille coloree pour afficher un statut. */
    public static String badge(String statut) {
        if (statut == null) {
            return "";
        }
        return "<span class=\"badge " + classeStatut(statut) + "\">" + libelleStatut(statut) + "</span>";
    }

    public static String libelleMode(String mode) {
        if (mode == null) {
            return "";
        }
        switch (mode) {
            case "ESPECES": return "Espèces";
            case "VIREMENT": return "Virement";
            case "CHEQUE": return "Chèque";
            default: return "Autre";
        }
    }

    public static String libelleRole(String role) {
        switch (role) {
            case "ADMIN": return "Administrateur";
            case "COMMERCIAL": return "Commercial";
            case "MAGASINIER": return "Magasinier";
            case "COMPTABLE": return "Comptable";
            default: return role;
        }
    }

    // ---------- Conversions des champs de formulaire ----------

    public static BigDecimal toDecimal(String s, String nomChamp) throws GestionException {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(s.trim().replace(" ", "").replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new GestionException("La valeur du champ « " + nomChamp + " » n'est pas un nombre valide.");
        }
    }

    public static int toInt(String s, String nomChamp) throws GestionException {
        if (s == null || s.trim().isEmpty()) {
            throw new GestionException("Le champ « " + nomChamp + " » est obligatoire.");
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            throw new GestionException("Le champ « " + nomChamp + " » doit être un nombre entier.");
        }
    }

    /** Date au format yyyy-MM-dd (celui du champ HTML type="date"). Retourne null si vide. */
    public static LocalDate toDate(String s, String nomChamp) throws GestionException {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException e) {
            throw new GestionException("La date du champ « " + nomChamp + " » est invalide.");
        }
    }

    // ---------- Calculs ----------

    /** TVA d'une ligne : HT x taux / 100, arrondie a 3 decimales. */
    public static BigDecimal tva(BigDecimal ht, BigDecimal taux) {
        return ht.multiply(taux).divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP);
    }

    /** Numero de document : prefixe + annee + numero sur 4 chiffres (ex : CMD-2026-0007). */
    public static String numero(String prefixe, int id) {
        return prefixe + "-" + LocalDate.now().getYear() + "-" + String.format("%04d", id);
    }

    // ---------- Mot de passe ----------

    /** Hash SHA-256 du mot de passe, en hexadecimal minuscule. */
    public static String hash(String motDePasse) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] octets = md.digest(motDePasse.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : octets) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
