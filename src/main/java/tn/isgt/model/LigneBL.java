package tn.isgt.model;

import java.math.BigDecimal;

/**
 * Ligne d'un bon de livraison : quantite effectivement livree pour une ligne de commande.
 */
public class LigneBL {

    private int idLigneBl;
    private int idBl;
    private int idLigneCommande;
    private int quantiteLivree;

    // Informations complementaires (non stockees dans la table)
    private String blNumero;
    private String reference;
    private String designation;
    private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = BigDecimal.ZERO;
    private int quantiteCommandee;

    public LigneBL() {
    }

    public LigneBL(int idLigneBl, int idBl, int idLigneCommande, int quantiteLivree) {
        this.idLigneBl = idLigneBl;
        this.idBl = idBl;
        this.idLigneCommande = idLigneCommande;
        this.quantiteLivree = quantiteLivree;
    }

    public int getIdLigneBl() {
        return idLigneBl;
    }

    public void setIdLigneBl(int idLigneBl) {
        this.idLigneBl = idLigneBl;
    }

    public int getIdBl() {
        return idBl;
    }

    public void setIdBl(int idBl) {
        this.idBl = idBl;
    }

    public int getIdLigneCommande() {
        return idLigneCommande;
    }

    public void setIdLigneCommande(int idLigneCommande) {
        this.idLigneCommande = idLigneCommande;
    }

    public int getQuantiteLivree() {
        return quantiteLivree;
    }

    public void setQuantiteLivree(int quantiteLivree) {
        this.quantiteLivree = quantiteLivree;
    }

    public String getBlNumero() {
        return blNumero;
    }

    public void setBlNumero(String blNumero) {
        this.blNumero = blNumero;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public BigDecimal getPrixUnitaireHt() {
        return prixUnitaireHt;
    }

    public void setPrixUnitaireHt(BigDecimal prixUnitaireHt) {
        this.prixUnitaireHt = prixUnitaireHt;
    }

    public BigDecimal getTauxTva() {
        return tauxTva;
    }

    public void setTauxTva(BigDecimal tauxTva) {
        this.tauxTva = tauxTva;
    }

    public int getQuantiteCommandee() {
        return quantiteCommandee;
    }

    public void setQuantiteCommandee(int quantiteCommandee) {
        this.quantiteCommandee = quantiteCommandee;
    }

    public BigDecimal getMontantHt() {
        return prixUnitaireHt.multiply(new BigDecimal(quantiteLivree)).setScale(3);
    }

    public BigDecimal getMontantTva() {
        return tn.isgt.util.Util.tva(getMontantHt(), tauxTva);
    }
}
