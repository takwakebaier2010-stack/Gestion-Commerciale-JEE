package tn.isgt.model;

/**
 * Client de l'entreprise (professionnel ou particulier).
 */
public class Client {

    private int idClient;
    private String raisonSociale;
    private String adresse;
    private String telephone;
    private String email;
    private String identifiantFiscal;
    private boolean actif;

    public Client() {
    }

    public Client(int idClient, String raisonSociale, String adresse, String telephone, String email, String identifiantFiscal, boolean actif) {
        this.idClient = idClient;
        this.raisonSociale = raisonSociale;
        this.adresse = adresse;
        this.telephone = telephone;
        this.email = email;
        this.identifiantFiscal = identifiantFiscal;
        this.actif = actif;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public String getRaisonSociale() {
        return raisonSociale;
    }

    public void setRaisonSociale(String raisonSociale) {
        this.raisonSociale = raisonSociale;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getIdentifiantFiscal() {
        return identifiantFiscal;
    }

    public void setIdentifiantFiscal(String identifiantFiscal) {
        this.identifiantFiscal = identifiantFiscal;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
