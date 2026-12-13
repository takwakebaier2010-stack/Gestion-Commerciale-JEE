package tn.isgt.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Reglement (paiement) associe a une facture.
 */
public class Reglement {

    private int idReglement;
    private LocalDate dateReglement;
    private BigDecimal montant;
    private String modeReglement;
    private String reference;
    private int idFacture;

    // Informations complementaires (non stockees dans la table)
    private String factureNumero;

    public Reglement() {
    }

    public Reglement(int idReglement, LocalDate dateReglement, BigDecimal montant, String modeReglement, String reference, int idFacture) {
        this.idReglement = idReglement;
        this.dateReglement = dateReglement;
        this.montant = montant;
        this.modeReglement = modeReglement;
        this.reference = reference;
        this.idFacture = idFacture;
    }

    public int getIdReglement() {
        return idReglement;
    }

    public void setIdReglement(int idReglement) {
        this.idReglement = idReglement;
    }

    public LocalDate getDateReglement() {
        return dateReglement;
    }

    public void setDateReglement(LocalDate dateReglement) {
        this.dateReglement = dateReglement;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public String getModeReglement() {
        return modeReglement;
    }

    public void setModeReglement(String modeReglement) {
        this.modeReglement = modeReglement;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int idFacture) {
        this.idFacture = idFacture;
    }

    public String getFactureNumero() {
        return factureNumero;
    }

    public void setFactureNumero(String factureNumero) {
        this.factureNumero = factureNumero;
    }
}
