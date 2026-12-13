package tn.isgt.model;

import java.math.BigDecimal;

/**
 * Produit vendu par l'entreprise.
 */
public class Produit {

    private int idProduit;
    private String reference;
    private String designation;
    private BigDecimal prixHt;
    private BigDecimal tauxTva;
    private int quantiteStock;
    private boolean actif;

    public Produit() {
    }

    public Produit(int idProduit, String reference, String designation, BigDecimal prixHt, BigDecimal tauxTva, int quantiteStock, boolean actif) {
        this.idProduit = idProduit;
        this.reference = reference;
        this.designation = designation;
        this.prixHt = prixHt;
        this.tauxTva = tauxTva;
        this.quantiteStock = quantiteStock;
        this.actif = actif;
    }

    public int getIdProduit() {
        return idProduit;
    }

    public void setIdProduit(int idProduit) {
        this.idProduit = idProduit;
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

    public BigDecimal getPrixHt() {
        return prixHt;
    }

    public void setPrixHt(BigDecimal prixHt) {
        this.prixHt = prixHt;
    }

    public BigDecimal getTauxTva() {
        return tauxTva;
    }

    public void setTauxTva(BigDecimal tauxTva) {
        this.tauxTva = tauxTva;
    }

    public int getQuantiteStock() {
        return quantiteStock;
    }

    public void setQuantiteStock(int quantiteStock) {
        this.quantiteStock = quantiteStock;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
