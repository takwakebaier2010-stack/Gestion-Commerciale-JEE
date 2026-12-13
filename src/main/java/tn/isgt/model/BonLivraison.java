package tn.isgt.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Bon de livraison (entete) lie a une commande.
 */
public class BonLivraison {

    private int idBl;
    private String numero;
    private LocalDate dateBl;
    private String statut;
    private int idCommande;

    // Informations complementaires (non stockees dans la table)
    private String commandeNumero;
    private String clientNom;
    private List<LigneBL> lignes = new ArrayList<>();

    public BonLivraison() {
    }

    public BonLivraison(int idBl, String numero, LocalDate dateBl, String statut, int idCommande) {
        this.idBl = idBl;
        this.numero = numero;
        this.dateBl = dateBl;
        this.statut = statut;
        this.idCommande = idCommande;
    }

    public int getIdBl() {
        return idBl;
    }

    public void setIdBl(int idBl) {
        this.idBl = idBl;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public LocalDate getDateBl() {
        return dateBl;
    }

    public void setDateBl(LocalDate dateBl) {
        this.dateBl = dateBl;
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

    public List<LigneBL> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneBL> lignes) {
        this.lignes = lignes;
    }

    public int getQuantiteTotale() {
        int total = 0;
        for (LigneBL l : lignes) {
            total += l.getQuantiteLivree();
        }
        return total;
    }
}
