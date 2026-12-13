package tn.isgt.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import tn.isgt.dao.HistoriqueDAO;
import tn.isgt.dao.UtilisateurDAO;
import tn.isgt.model.Utilisateur;
import tn.isgt.util.GestionException;

/** Gestion des comptes utilisateurs et de leurs roles (reserve a l'administrateur). */
@WebServlet("/utilisateurs")
public class UtilisateurServlet extends BaseServlet {

    private UtilisateurDAO dao = new UtilisateurDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = param(req, "action");
        try {
            if (action.equals("nouveau")) {
                Utilisateur u = new Utilisateur();
                u.setActif(true);
                req.setAttribute("compte", u);
                afficher(req, resp, "utilisateurs/form", "Nouvel utilisateur", "utilisateurs");

            } else if (action.equals("modifier")) {
                Utilisateur u = dao.trouver(entier(req, "id"));
                if (u == null) {
                    erreur(req, "Utilisateur introuvable.");
                    redirection(req, resp, "/utilisateurs");
                    return;
                }
                req.setAttribute("compte", u);
                afficher(req, resp, "utilisateurs/form", "Modifier l'utilisateur", "utilisateurs");

            } else {
                req.setAttribute("comptes", dao.lister());
                afficher(req, resp, "utilisateurs/liste", "Utilisateurs", "utilisateurs");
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
                // Roles coches dans le formulaire -> "COMMERCIAL,COMPTABLE"
                List<String> roles = new ArrayList<>();
                String[] coches = req.getParameterValues("roles");
                if (coches != null) {
                    for (String r : coches) {
                        if (r.equals("ADMIN") || r.equals("COMMERCIAL") || r.equals("MAGASINIER") || r.equals("COMPTABLE")) {
                            roles.add(r);
                        }
                    }
                }
                Utilisateur u = new Utilisateur(id, param(req, "nom"), param(req, "prenom"), param(req, "email").toLowerCase(),
                        "", String.join(",", roles), req.getParameter("actif") != null);
                String motDePasse = req.getParameter("motDePasse") == null ? "" : req.getParameter("motDePasse");

                String probleme = verifier(u, motDePasse);
                if (probleme == null && id == idUser(req) && !u.isActif()) {
                    probleme = "Vous ne pouvez pas désactiver votre propre compte.";
                }
                if (probleme == null && id == idUser(req) && !u.aRole("ADMIN")) {
                    probleme = "Vous ne pouvez pas retirer votre propre rôle d'administrateur.";
                }
                if (probleme != null) {
                    erreur(req, probleme);
                    req.setAttribute("compte", u);
                    afficher(req, resp, "utilisateurs/form", id == 0 ? "Nouvel utilisateur" : "Modifier l'utilisateur", "utilisateurs");
                    return;
                }
                try {
                    dao.enregistrer(u, motDePasse);
                } catch (GestionException e) {
                    erreur(req, e.getMessage());
                    req.setAttribute("compte", u);
                    afficher(req, resp, "utilisateurs/form", id == 0 ? "Nouvel utilisateur" : "Modifier l'utilisateur", "utilisateurs");
                    return;
                }
                HistoriqueDAO.ajouter(idUser(req), id == 0 ? "UTILISATEUR_AJOUT" : "UTILISATEUR_MODIFICATION",
                        (id == 0 ? "Ajout" : "Modification") + " du compte " + u.getEmail());
                succes(req, id == 0 ? "Le compte a été créé." : "Le compte a été modifié.");
                redirection(req, resp, "/utilisateurs");

            } else if (action.equals("activer") || action.equals("desactiver")) {
                if (id == idUser(req)) {
                    erreur(req, "Vous ne pouvez pas désactiver votre propre compte.");
                } else {
                    dao.changerActif(id, action.equals("activer"));
                    succes(req, action.equals("activer") ? "Compte réactivé." : "Compte désactivé.");
                }
                redirection(req, resp, "/utilisateurs");

            } else {
                redirection(req, resp, "/utilisateurs");
            }
        } catch (SQLException e) {
            erreurTechnique(req, resp, e);
        }
    }

    private String verifier(Utilisateur u, String motDePasse) {
        if (u.getNom().isEmpty() || u.getPrenom().isEmpty()) {
            return "Le nom et le prénom sont obligatoires.";
        }
        if (!u.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return "L'adresse email n'est pas valide.";
        }
        if (u.getRole().isEmpty()) {
            return "Choisissez au moins un rôle.";
        }
        if (u.getIdUtilisateur() == 0 && motDePasse.length() < 6) {
            return "Le mot de passe doit contenir au moins 6 caractères.";
        }
        if (u.getIdUtilisateur() != 0 && !motDePasse.isEmpty() && motDePasse.length() < 6) {
            return "Le nouveau mot de passe doit contenir au moins 6 caractères.";
        }
        return null;
    }
}
