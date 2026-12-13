package tn.isgt.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import tn.isgt.dao.HistoriqueDAO;
import tn.isgt.dao.ProduitDAO;
import tn.isgt.model.Produit;
import tn.isgt.util.GestionException;
import tn.isgt.util.Util;

/** Gestion des produits et du stock. */
@WebServlet("/produits")
public class ProduitServlet extends BaseServlet {

    private ProduitDAO dao = new ProduitDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        try {
            if (action.equals("nouveau")) {
                Produit p = new Produit();
                p.setTauxTva(new BigDecimal("19"));
                p.setPrixHt(BigDecimal.ZERO);
                req.setAttribute("produit", p);
                afficher(req, resp, "produits/form", "Nouveau produit", "produits");

            } else if (action.equals("modifier")) {
                Produit p = dao.trouver(entier(req, "id"));
                if (p == null) {
                    erreur(req, "Produit introuvable.");
                    redirection(req, resp, "/produits");
                    return;
                }
                req.setAttribute("produit", p);
                afficher(req, resp, "produits/form", "Modifier le produit", "produits");

            } else {
                String recherche = param(req, "q");
                req.setAttribute("q", recherche);
                req.setAttribute("produits", dao.lister(recherche, false));
                afficher(req, resp, "produits/liste", "Produits et stock", "produits");
            }
        } catch (SQLException e) {
            erreurTechnique(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        int id = entier(req, "id");
        Produit p = new Produit();
        try {
            if (action.equals("enregistrer")) {
                p.setIdProduit(id);
                p.setReference(param(req, "reference").toUpperCase());
                p.setDesignation(param(req, "designation"));
                p.setActif(true);
                try {
                    p.setPrixHt(Util.toDecimal(param(req, "prixHt"), "Prix HT"));
                    p.setTauxTva(Util.toDecimal(param(req, "tauxTva"), "Taux de TVA"));
                    p.setQuantiteStock(Util.toInt(param(req, "quantiteStock"), "Quantité en stock"));
                    verifier(p);
                    dao.enregistrer(p);
                } catch (GestionException e) {
                    // On reaffiche le formulaire avec les valeurs saisies
                    erreur(req, e.getMessage());
                    req.setAttribute("produit", p);
                    afficher(req, resp, "produits/form", id == 0 ? "Nouveau produit" : "Modifier le produit", "produits");
                    return;
                }
                HistoriqueDAO.ajouter(idUser(req), id == 0 ? "PRODUIT_AJOUT" : "PRODUIT_MODIFICATION",
                        (id == 0 ? "Ajout" : "Modification") + " du produit " + p.getReference());
                succes(req, id == 0 ? "Le produit a été ajouté." : "Le produit a été modifié.");
                redirection(req, resp, "/produits");

            } else if (action.equals("desactiver") || action.equals("activer")) {
                dao.changerActif(id, action.equals("activer"));
                succes(req, action.equals("activer") ? "Produit réactivé." : "Produit désactivé.");
                redirection(req, resp, "/produits");

            } else {
                redirection(req, resp, "/produits");
            }
        } catch (SQLException e) {
            erreurTechnique(req, resp, e);
        }
    }

    private void verifier(Produit p) throws GestionException {
        if (p.getReference().isEmpty()) {
            throw new GestionException("La référence est obligatoire.");
        }
        if (p.getDesignation().isEmpty()) {
            throw new GestionException("La désignation est obligatoire.");
        }
        if (p.getPrixHt() == null || p.getPrixHt().signum() < 0) {
            throw new GestionException("Le prix HT doit être un nombre positif ou nul.");
        }
        if (p.getTauxTva() == null || p.getTauxTva().signum() < 0 || p.getTauxTva().compareTo(new BigDecimal("100")) > 0) {
            throw new GestionException("Le taux de TVA doit être compris entre 0 et 100.");
        }
        if (p.getQuantiteStock() < 0) {
            throw new GestionException("Le stock ne peut pas être négatif.");
        }
    }
}
