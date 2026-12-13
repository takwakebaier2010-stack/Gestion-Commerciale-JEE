package tn.isgt.model;

import java.math.BigDecimal;

/**
 * Ligne d'une commande : un produit, une quantite et le prix applique (conserve).
 */
public class LigneCommande {

    private int idLigne;
    private int idCommande;
    private int idProduit;
    private int quantite;
    private BigDecimal prixUnitaireHt;
    private BigDecimal tauxTva;

    // Informations complementaires (non stockees dans la table)
    private String reference;
    private String designation;
    private int quantiteLivree;
    private int stock;

    public LigneCommande() {
    }

    public LigneCommande(int idLigne, int idCommande, int idProduit, int quantite, BigDecimal prixUnitaireHt, BigDecimal tauxTva) {
        this.idLigne = idLigne;
        this.idCommande = idCommande;
        this.idProduit = idProduit;
        this.quantite = quantite;
        this.prixUnitaireHt = prixUnitaireHt;
        this.tauxTva = tauxTva;
    }

    public int getIdLigne() {
        return idLigne;
    }

    public void setIdLigne(int idLigne) {
        this.idLigne = idLigne;
    }

    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int idCommande) {
        this.idCommande = idCommande;
    }

    public int getIdProduit() {
        return idProduit;
    }

    public void setIdProduit(int idProduit) {
        this.idProduit = idProduit;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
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

    public int getQuantiteLivree() {
        return quantiteLivree;
    }

    public void setQuantiteLivree(int quantiteLivree) {
        this.quantiteLivree = quantiteLivree;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getResteALivrer() {
        return quantite - quantiteLivree;
    }

    public BigDecimal getMontantHt() {
        return prixUnitaireHt.multiply(new BigDecimal(quantite)).setScale(3);
    }

    public BigDecimal getMontantTva() {
        return tn.isgt.util.Util.tva(getMontantHt(), tauxTva);
    }

    public BigDecimal getMontantTtc() {
        return getMontantHt().add(getMontantTva());
    }
}
