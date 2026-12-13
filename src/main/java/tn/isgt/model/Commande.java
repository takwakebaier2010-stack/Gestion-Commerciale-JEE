package tn.isgt.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Commande d'un client (entete). Les lignes sont dans LigneCommande.
 */
public class Commande {

    private int idCommande;
    private String numero;
    private LocalDate dateCommande;
    private String statut;
    private int idClient;
    private int idUtilisateur;

    // Informations complementaires (non stockees dans la table)
    private String clientNom;
    private String utilisateurNom;
    private BigDecimal montantHt = BigDecimal.ZERO;
    private BigDecimal montantTva = BigDecimal.ZERO;
    private List<LigneCommande> lignes = new ArrayList<>();
    private int resteALivrer;
    private int resteAFacturer;
    private BigDecimal resteAPayer = BigDecimal.ZERO;

    public Commande() {
    }

    public Commande(int idCommande, String numero, LocalDate dateCommande, String statut, int idClient, int idUtilisateur) {
        this.idCommande = idCommande;
        this.numero = numero;
        this.dateCommande = dateCommande;
        this.statut = statut;
        this.idClient = idClient;
        this.idUtilisateur = idUtilisateur;
    }

    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int idCommande) {
        this.idCommande = idCommande;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public LocalDate getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(LocalDate dateCommande) {
        this.dateCommande = dateCommande;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public int getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(int idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public String getClientNom() {
        return clientNom;
    }

    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }

    public String getUtilisateurNom() {
        return utilisateurNom;
    }

    public void setUtilisateurNom(String utilisateurNom) {
        this.utilisateurNom = utilisateurNom;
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

    public List<LigneCommande> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneCommande> lignes) {
        this.lignes = lignes;
    }

    public int getResteALivrer() {
        return resteALivrer;
    }

    public void setResteALivrer(int resteALivrer) {
        this.resteALivrer = resteALivrer;
    }

    public int getResteAFacturer() {
        return resteAFacturer;
    }

    public void setResteAFacturer(int resteAFacturer) {
        this.resteAFacturer = resteAFacturer;
    }

    public BigDecimal getResteAPayer() {
        return resteAPayer;
    }

    public void setResteAPayer(BigDecimal resteAPayer) {
        this.resteAPayer = resteAPayer;
    }

    public BigDecimal getMontantTtc() {
        return montantHt.add(montantTva);
    }
}
