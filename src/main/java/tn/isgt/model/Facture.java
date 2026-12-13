package tn.isgt.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Facture creee a partir de bons de livraison.
 */
public class Facture {

    private int idFacture;
    private String numero;
    private LocalDate dateFacture;
    private BigDecimal montantHt;
    private BigDecimal montantTva;
    private BigDecimal montantTtc;
    private String statut;
    private int idCommande;

    // Informations complementaires (non stockees dans la table)
    private String commandeNumero;
    private String clientNom;
    private int idClient;
    private BigDecimal totalRegle = BigDecimal.ZERO;
    private List<LigneFacture> lignes = new ArrayList<>();
    private List<Reglement> reglements = new ArrayList<>();

    public Facture() {
    }

    public Facture(int idFacture, String numero, LocalDate dateFacture, BigDecimal montantHt, BigDecimal montantTva, BigDecimal montantTtc, String statut, int idCommande) {
        this.idFacture = idFacture;
        this.numero = numero;
        this.dateFacture = dateFacture;
        this.montantHt = montantHt;
        this.montantTva = montantTva;
        this.montantTtc = montantTtc;
        this.statut = statut;
        this.idCommande = idCommande;
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int idFacture) {
        this.idFacture = idFacture;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public LocalDate getDateFacture() {
        return dateFacture;
    }

    public void setDateFacture(LocalDate dateFacture) {
        this.dateFacture = dateFacture;
    }

    public BigDecimal getMontantHt() {
        return montantHt;
    }

    public void setMontantHt(BigDecimal montantHt) {
        this.montantHt = montantHt;
    }

    public BigDecimal getMontantTva() {
        return montantTva;
    }

    public void setMontantTva(BigDecimal montantTva) {
        this.montantTva = montantTva;
    }

    public BigDecimal getMontantTtc() {
        return montantTtc;
    }

    public void setMontantTtc(BigDecimal montantTtc) {
        this.montantTtc = montantTtc;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int idCommande) {
        this.idCommande = idCommande;
    }

    public String getCommandeNumero() {
        return commandeNumero;
    }

    public void setCommandeNumero(String commandeNumero) {
        this.commandeNumero = commandeNumero;
    }

    public String getClientNom() {
        return clientNom;
    }

    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public BigDecimal getTotalRegle() {
        return totalRegle;
    }

    public void setTotalRegle(BigDecimal totalRegle) {
        this.totalRegle = totalRegle;
    }

    public List<LigneFacture> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneFacture> lignes) {
        this.lignes = lignes;
    }

    public List<Reglement> getReglements() {
        return reglements;
    }

    public void setReglements(List<Reglement> reglements) {
        this.reglements = reglements;
    }

    /** Reste a payer = montant TTC - total des reglements. */
    public BigDecimal getResteAPayer() {
        return montantTtc.subtract(totalRegle);
    }
}
