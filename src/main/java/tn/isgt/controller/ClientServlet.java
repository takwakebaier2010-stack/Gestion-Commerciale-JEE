package tn.isgt.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import tn.isgt.dao.ClientDAO;
import tn.isgt.dao.CommandeDAO;
import tn.isgt.dao.FactureDAO;
import tn.isgt.dao.HistoriqueDAO;
import tn.isgt.model.Client;
import tn.isgt.util.GestionException;

/** Gestion des clients : liste, recherche, ajout, modification, desactivation, historique. */
@WebServlet("/clients")
public class ClientServlet extends BaseServlet {

    private ClientDAO dao = new ClientDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        try {
            if (action.equals("nouveau")) {
                req.setAttribute("client", new Client());
                afficher(req, resp, "clients/form", "Nouveau client", "clients");

            } else if (action.equals("modifier") || action.equals("detail")) {
                Client c = dao.trouver(entier(req, "id"));
                if (c == null) {
                    erreur(req, "Client introuvable.");
                    redirection(req, resp, "/clients");
                    return;
                }
                req.setAttribute("client", c);
                if (action.equals("modifier")) {
                    afficher(req, resp, "clients/form", "Modifier le client", "clients");
                } else {
                    // Historique du client : ses commandes et ses factures
                    req.setAttribute("commandes", new CommandeDAO().lister("", "", null, null, c.getIdClient()));
                    req.setAttribute("factures", new FactureDAO().lister("", "", "", c.getIdClient(), 0));
                    afficher(req, resp, "clients/detail", c.getRaisonSociale(), "clients");
                }

            } else {
                String recherche = param(req, "q");
                req.setAttribute("q", recherche);
                req.setAttribute("clients", dao.lister(recherche, false));
                afficher(req, resp, "clients/liste", "Clients", "clients");
            }
        } catch (SQLException e) {
            erreurTechnique(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        int id = entier(req, "id");
        try {
            if (action.equals("enregistrer")) {
                Client c = new Client(id, param(req, "raisonSociale"), param(req, "adresse"), param(req, "telephone"),
                        param(req, "email"), param(req, "identifiantFiscal"), true);
                String probleme = verifier(c);
                if (probleme != null) {
                    // On reaffiche le formulaire avec ce que l'utilisateur a saisi
                    erreur(req, probleme);
                    req.setAttribute("client", c);
                    afficher(req, resp, "clients/form", id == 0 ? "Nouveau client" : "Modifier le client", "clients");
                    return;
                }
                if (id == 0) {
                    dao.ajouter(c);
                    HistoriqueDAO.ajouter(idUser(req), "CLIENT_AJOUT", "Ajout du client " + c.getRaisonSociale());
                    succes(req, "Le client a été ajouté.");
                } else {
                    dao.modifier(c);
                    HistoriqueDAO.ajouter(idUser(req), "CLIENT_MODIFICATION", "Modification du client " + c.getRaisonSociale());
                    succes(req, "Les informations du client ont été modifiées.");
                }
                redirection(req, resp, "/clients");

            } else if (action.equals("desactiver") || action.equals("activer")) {
                dao.changerActif(id, action.equals("activer"));
                HistoriqueDAO.ajouter(idUser(req), "CLIENT_STATUT", "Client n° " + id + " : " + action);
                succes(req, action.equals("activer") ? "Client réactivé." : "Client désactivé.");
                redirection(req, resp, "/clients?action=detail&id=" + id);

            } else if (action.equals("supprimer")) {
                dao.supprimer(id);
                HistoriqueDAO.ajouter(idUser(req), "CLIENT_SUPPRESSION", "Suppression du client n° " + id);
                succes(req, "Le client a été supprimé.");
                redirection(req, resp, "/clients");

            } else {
                redirection(req, resp, "/clients");
            }
        } catch (GestionException e) {
            erreur(req, e.getMessage());
            redirection(req, resp, "/clients?action=detail&id=" + id);
        } catch (SQLException e) {
            erreurTechnique(req, resp, e);
        }
    }

    // Controle des champs du formulaire : retourne un message d'erreur, ou null si tout est correct
    private String verifier(Client c) {
        if (c.getRaisonSociale().isEmpty()) {
            return "La raison sociale (ou le nom) est obligatoire.";
        }
        if (!c.getEmail().isEmpty() && !c.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return "L'adresse email n'est pas valide.";
        }
        if (!c.getTelephone().isEmpty() && !c.getTelephone().matches("^[0-9 +().-]{6,20}$")) {
            return "Le numéro de téléphone n'est pas valide.";
        }
        return null;
    }
}
