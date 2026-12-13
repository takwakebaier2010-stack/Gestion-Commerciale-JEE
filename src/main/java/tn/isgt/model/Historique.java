package tn.isgt.model;

import java.time.LocalDateTime;

/**
 * Trace d'une operation effectuee dans l'application.
 */
public class Historique {

    private int idHistorique;
    private LocalDateTime dateOperation;
    private String utilisateur;
    private String action;
    private String details;

    public Historique() {
    }

    public Historique(int idHistorique, LocalDateTime dateOperation, String utilisateur, String action, String details) {
        this.idHistorique = idHistorique;
        this.dateOperation = dateOperation;
        this.utilisateur = utilisateur;
        this.action = action;
        this.details = details;
    }

    public int getIdHistorique() {
        return idHistorique;
    }

    public void setIdHistorique(int idHistorique) {
        this.idHistorique = idHistorique;
    }

    public LocalDateTime getDateOperation() {
        return dateOperation;
    }

    public void setDateOperation(LocalDateTime dateOperation) {
        this.dateOperation = dateOperation;
    }

    public String getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(String utilisateur) {
        this.utilisateur = utilisateur;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
