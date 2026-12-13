package tn.isgt.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import tn.isgt.dao.BonLivraisonDAO;
import tn.isgt.dao.CommandeDAO;
import tn.isgt.model.BonLivraison;
import tn.isgt.model.Commande;
import tn.isgt.util.GestionException;

/** Bons de livraison : liste, creation (livraison partielle possible), detail, annulation. */
@WebServlet("/livraisons")
public class LivraisonServlet extends BaseServlet {

    private BonLivraisonDAO dao = new BonLivraisonDAO();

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
                if (!c.getStatut().equals("VALIDEE") && !c.getStatut().equals("PARTIELLEMENT_LIVREE")) {
                    erreur(req, "On ne peut livrer qu'une commande validée ou partiellement livrée.");
                    redirection(req, resp, "/commandes?action=detail&id=" + c.getIdCommande());
                    return;
                }
                req.setAttribute("commande", c);
                afficher(req, resp, "livraisons/nouveau", "Nouveau bon de livraison", "livraisons");

            } else if (action.equals("detail")) {
                BonLivraison b = dao.trouver(entier(req, "id"));
                if (b == null) {
                    erreur(req, "Bon de livraison introuvable.");
                    redirection(req, resp, "/livraisons");
                    return;
                }
                req.setAttribute("bl", b);
                afficher(req, resp, "livraisons/detail", "Bon de livraison " + b.getNumero(), "livraisons");

            } else {
                String numero = param(req, "numero");
                String client = param(req, "client");
                String statut = param(req, "statut");
                req.setAttribute("numero", numero);
                req.setAttribute("client", client);
                req.setAttribute("statut", statut);
                req.setAttribute("bons", dao.lister(numero, client, statut, 0));
                afficher(req, resp, "livraisons/liste", "Bons de livraison", "livraisons");
            }
        } catch (SQLException e) {
            erreurTechnique(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        int idCommande = entier(req, "idCommande");
        try {
            if (action.equals("creer")) {
                // Les champs du formulaire s'appellent qte_<id de la ligne de commande>
                Map<Integer, Integer> quantites = new LinkedHashMap<>();
                for (String nom : req.getParameterMap().keySet()) {
                    if (nom.startsWith("qte_")) {
                        String valeur = param(req, nom);
                        if (valeur.isEmpty()) {
                            continue;
                        }
                        try {
                            quantites.put(Integer.parseInt(nom.substring(4)), Integer.parseInt(valeur));
                        } catch (NumberFormatException e) {
                            throw new GestionException("Les quantités à livrer doivent être des nombres entiers.");
                        }
                    }
                }
                int idBl = dao.creer(idCommande, quantites, idUser(req));
                succes(req, "Bon de livraison créé : le stock et le statut de la commande ont été mis à jour.");
                redirection(req, resp, "/livraisons?action=detail&id=" + idBl);

            } else if (action.equals("annuler")) {
                int idBl = entier(req, "id");
                dao.annuler(idBl, idUser(req));
                succes(req, "Bon de livraison annulé : le stock a été remis.");
                redirection(req, resp, "/livraisons?action=detail&id=" + idBl);

            } else {
                redirection(req, resp, "/livraisons");
            }
        } catch (GestionException e) {
            erreur(req, e.getMessage());
            if (action.equals("creer")) {
                redirection(req, resp, "/livraisons?action=nouveau&commande=" + idCommande);
            } else {
                redirection(req, resp, "/livraisons?action=detail&id=" + entier(req, "id"));
            }
        } catch (SQLException e) {
            erreurTechnique(req, resp, e);
        }
    }
}
