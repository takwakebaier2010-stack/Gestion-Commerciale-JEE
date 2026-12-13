package tn.isgt.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import tn.isgt.dao.BonLivraisonDAO;
import tn.isgt.dao.ClientDAO;
import tn.isgt.dao.CommandeDAO;
import tn.isgt.dao.FactureDAO;
import tn.isgt.dao.ProduitDAO;
import tn.isgt.model.Commande;
import tn.isgt.util.GestionException;
import tn.isgt.util.Util;

/** Gestion des commandes : liste, recherche, creation, lignes, validation, annulation. */
@WebServlet("/commandes")
public class CommandeServlet extends BaseServlet {

    private CommandeDAO dao = new CommandeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        try {
            if (action.equals("nouveau")) {
                req.setAttribute("clients", new ClientDAO().lister("", true));
                req.setAttribute("dateJour", LocalDate.now().toString());
                afficher(req, resp, "commandes/nouvelle", "Nouvelle commande", "commandes");

            } else if (action.equals("detail")) {
                Commande c = dao.trouver(entier(req, "id"));
                if (c == null) {
                    erreur(req, "Commande introuvable.");
                    redirection(req, resp, "/commandes");
                    return;
                }
                req.setAttribute("commande", c);
                req.setAttribute("produits", new ProduitDAO().lister("", true));
                req.setAttribute("bons", new BonLivraisonDAO().lister("", "", "", c.getIdCommande()));
                req.setAttribute("factures", new FactureDAO().lister("", "", "", 0, c.getIdCommande()));
                afficher(req, resp, "commandes/detail", "Commande " + c.getNumero(), "commandes");

            } else {
                // Liste avec recherche par client, statut et periode
                String client = param(req, "client");
                String statut = param(req, "statut");
                LocalDate du = null;
                LocalDate au = null;
                try {
                    du = Util.toDate(param(req, "du"), "Du");
                    au = Util.toDate(param(req, "au"), "Au");
                } catch (GestionException e) {
                    erreur(req, e.getMessage());
                }
                req.setAttribute("client", client);
                req.setAttribute("statut", statut);
                req.setAttribute("du", param(req, "du"));
                req.setAttribute("au", param(req, "au"));
                req.setAttribute("commandes", dao.lister(client, statut, du, au, 0));
                afficher(req, resp, "commandes/liste", "Commandes", "commandes");
            }
        } catch (SQLException e) {
            erreurTechnique(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        int idCommande = entier(req, "id");
        try {
            if (action.equals("creer")) {
                LocalDate date = Util.toDate(param(req, "date"), "Date");
                if (date == null) {
                    throw new GestionException("La date de la commande est obligatoire.");
                }
                int idClient = entier(req, "idClient");
                if (idClient == 0) {
                    throw new GestionException("Choisissez un client.");
                }
                int id = dao.creer(idClient, date, idUser(req));
                succes(req, "Commande créée. Ajoutez maintenant les produits.");
                redirection(req, resp, "/commandes?action=detail&id=" + id);
                return;

            } else if (action.equals("ajouterLigne")) {
                int idProduit = entier(req, "idProduit");
                if (idProduit == 0) {
                    throw new GestionException("Choisissez un produit.");
                }
                int quantite = Util.toInt(param(req, "quantite"), "Quantité");
                dao.ajouterLigne(idCommande, idProduit, quantite, Util.toDecimal(param(req, "prix"), "Prix"));
                succes(req, "Ligne ajoutée.");

            } else if (action.equals("majLigne")) {
                dao.modifierQuantiteLigne(idCommande, entier(req, "idLigne"), Util.toInt(param(req, "quantite"), "Quantité"));
                succes(req, "Quantité modifiée.");

            } else if (action.equals("supprimerLigne")) {
                dao.supprimerLigne(idCommande, entier(req, "idLigne"));
                succes(req, "Ligne supprimée.");

            } else if (action.equals("valider")) {
                dao.valider(idCommande, idUser(req));
                succes(req, "Commande validée : elle peut maintenant être livrée.");

            } else if (action.equals("annuler")) {
                dao.annuler(idCommande, idUser(req));
                succes(req, "Commande annulée.");

            } else if (action.equals("supprimer")) {
                dao.supprimerBrouillon(idCommande, idUser(req));
                succes(req, "Brouillon supprimé.");
                redirection(req, resp, "/commandes");
                return;
            }
        } catch (GestionException e) {
            erreur(req, e.getMessage());
            if (action.equals("creer")) {
                redirection(req, resp, "/commandes?action=nouveau");
                return;
            }
        } catch (SQLException e) {
            erreurTechnique(req, resp, e);
            return;
        }
        redirection(req, resp, "/commandes?action=detail&id=" + idCommande);
    }
}
