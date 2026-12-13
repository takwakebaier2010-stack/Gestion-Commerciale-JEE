package tn.isgt.model;

import java.math.BigDecimal;

/**
 * Ligne de facture : quantite livree et facturee, avec le prix de la commande.
 */
public class LigneFacture {

    private int idLigneFacture;
    private int idFacture;
    private int idLigneBl;
    private int quantiteFacturee;
    private BigDecimal prixUnitaireHt;
    private BigDecimal tauxTva;

    // Informations complementaires (non stockees dans la table)
    private String reference;
    private String designation;
    private String blNumero;

    public LigneFacture() {
    }

    public LigneFacture(int idLigneFacture, int idFacture, int idLigneBl, int quantiteFacturee, BigDecimal prixUnitaireHt, BigDecimal tauxTva) {
        this.idLigneFacture = idLigneFacture;
        this.idFacture = idFacture;
        this.idLigneBl = idLigneBl;
        this.quantiteFacturee = quantiteFacturee;
        this.prixUnitaireHt = prixUnitaireHt;
        this.tauxTva = tauxTva;
    }

    public int getIdLigneFacture() {
        return idLigneFacture;
    }

    public void setIdLigneFacture(int idLigneFacture) {
        this.idLigneFacture = idLigneFacture;
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int idFacture) {
        this.idFacture = idFacture;
    }

    public int getIdLigneBl() {
        return idLigneBl;
    }

    public void setIdLigneBl(int idLigneBl) {
        this.idLigneBl = idLigneBl;
    }

    public int getQuantiteFacturee() {
        return quantiteFacturee;
    }

    public void setQuantiteFacturee(int quantiteFacturee) {
        this.quantiteFacturee = quantiteFacturee;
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

    public String getBlNumero() {
        return blNumero;
    }

    public void setBlNumero(String blNumero) {
        this.blNumero = blNumero;
    }

    public BigDecimal getMontantHt() {
        return prixUnitaireHt.multiply(new BigDecimal(quantiteFacturee)).setScale(3);
    }

    public BigDecimal getMontantTva() {
        return tn.isgt.util.Util.tva(getMontantHt(), tauxTva);
    }
}
