package tn.isgt.model;

import java.math.BigDecimal;

/**
 * Indicateurs affiches sur le tableau de bord.
 */
public class Statistiques {

    private int nbCommandes;
    private int nbCommandesALivrer;
    private BigDecimal montantVentes;
    private int nbFacturesNonReglees;
    private BigDecimal resteAPayer;
    private int nbReglements;
    private BigDecimal montantReglements;

    public Statistiques() {
    }

    public Statistiques(int nbCommandes, int nbCommandesALivrer, BigDecimal montantVentes, int nbFacturesNonReglees, BigDecimal resteAPayer, int nbReglements, BigDecimal montantReglements) {
        this.nbCommandes = nbCommandes;
        this.nbCommandesALivrer = nbCommandesALivrer;
        this.montantVentes = montantVentes;
        this.nbFacturesNonReglees = nbFacturesNonReglees;
        this.resteAPayer = resteAPayer;
        this.nbReglements = nbReglements;
        this.montantReglements = montantReglements;
    }

    public int getNbCommandes() {
        return nbCommandes;
    }

    public void setNbCommandes(int nbCommandes) {
        this.nbCommandes = nbCommandes;
    }

    public int getNbCommandesALivrer() {
        return nbCommandesALivrer;
    }

    public void setNbCommandesALivrer(int nbCommandesALivrer) {
        this.nbCommandesALivrer = nbCommandesALivrer;
    }

    public BigDecimal getMontantVentes() {
        return montantVentes;
    }

    public void setMontantVentes(BigDecimal montantVentes) {
        this.montantVentes = montantVentes;
    }

    public int getNbFacturesNonReglees() {
        return nbFacturesNonReglees;
    }

    public void setNbFacturesNonReglees(int nbFacturesNonReglees) {
        this.nbFacturesNonReglees = nbFacturesNonReglees;
    }

    public BigDecimal getResteAPayer() {
        return resteAPayer;
    }

    public void setResteAPayer(BigDecimal resteAPayer) {
        this.resteAPayer = resteAPayer;
    }

    public int getNbReglements() {
        return nbReglements;
    }

    public void setNbReglements(int nbReglements) {
        this.nbReglements = nbReglements;
    }

    public BigDecimal getMontantReglements() {
        return montantReglements;
    }

    public void setMontantReglements(BigDecimal montantReglements) {
        this.montantReglements = montantReglements;
    }
}
