package tn.isgt.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import tn.isgt.dao.CommandeDAO;
import tn.isgt.dao.FactureDAO;
import tn.isgt.dao.ReglementDAO;
import tn.isgt.model.Commande;
import tn.isgt.model.Facture;
import tn.isgt.model.Reglement;
import tn.isgt.util.GestionException;
import tn.isgt.util.Util;

/** Factures et reglements. */
@WebServlet("/factures")
public class FactureServlet extends BaseServlet {

    private FactureDAO dao = new FactureDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        try {
            if (action.equals("nouveau")) {
                Commande c = new CommandeDAO().trouver(entier(req, "commande"));
                if (c == null) {
                    erreur(req, "Commande introuvable.");
                    redirection(req, resp, "/commandes");
                    return;
                }
                req.setAttribute("commande", c);
                req.setAttribute("bons", dao.blsAFacturer(c.getIdCommande()));
                afficher(req, resp, "factures/nouvelle", "Nouvelle facture", "factures");

            } else if (action.equals("detail")) {
                Facture f = dao.trouver(entier(req, "id"));
                if (f == null) {
                    erreur(req, "Facture introuvable.");
                    redirection(req, resp, "/factures");
                    return;
                }
                req.setAttribute("facture", f);
                req.setAttribute("dateJour", LocalDate.now().toString());
                afficher(req, resp, "factures/detail", "Facture " + f.getNumero(), "factures");

            } else {
                String numero = param(req, "numero");
                String client = param(req, "client");
                String statut = param(req, "statut");
                req.setAttribute("numero", numero);
                req.setAttribute("client", client);
                req.setAttribute("statut", statut);
                req.setAttribute("factures", dao.lister(numero, client, statut, 0, 0));
                afficher(req, resp, "factures/liste", "Factures", "factures");
            }
        } catch (SQLException e) {
            erreurTechnique(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        int idFacture = entier(req, "id");
        int idCommande = entier(req, "idCommande");
        try {
            if (action.equals("creer")) {
                List<Integer> idBls = new ArrayList<>();
                String[] coches = req.getParameterValues("bl");
                if (coches != null) {
                    for (String s : coches) {
                        try {
                            idBls.add(Integer.parseInt(s));
                        } catch (NumberFormatException e) {
                            // valeur ignoree
                        }
                    }
                }
                int id = dao.creer(idCommande, idBls, idUser(req));
                succes(req, "Facture créée.");
                redirection(req, resp, "/factures?action=detail&id=" + id);

            } else if (action.equals("annuler")) {
                dao.annuler(idFacture, idUser(req));
                succes(req, "Facture annulée : ses quantités peuvent être refacturées.");
                redirection(req, resp, "/factures?action=detail&id=" + idFacture);

            } else if (action.equals("reglement")) {
                String mode = param(req, "mode");
                if (!mode.equals("ESPECES") && !mode.equals("VIREMENT") && !mode.equals("CHEQUE") && !mode.equals("AUTRE")) {
                    throw new GestionException("Choisissez un mode de règlement.");
                }
                Reglement r = new Reglement();
                r.setIdFacture(idFacture);
                r.setDateReglement(Util.toDate(param(req, "date"), "Date"));
                r.setMontant(Util.toDecimal(param(req, "montant"), "Montant"));
                r.setModeReglement(mode);
                r.setReference(param(req, "reference"));
                new ReglementDAO().enregistrer(r, idUser(req));
                succes(req, "Règlement enregistré.");
                redirection(req, resp, "/factures?action=detail&id=" + idFacture);

            } else {
                redirection(req, resp, "/factures");
            }
        } catch (GestionException e) {
            erreur(req, e.getMessage());
            if (action.equals("creer")) {
                redirection(req, resp, "/factures?action=nouveau&commande=" + idCommande);
            } else {
                redirection(req, resp, "/factures?action=detail&id=" + idFacture);
            }
        } catch (SQLException e) {
            erreurTechnique(req, resp, e);
        }
    }
}
