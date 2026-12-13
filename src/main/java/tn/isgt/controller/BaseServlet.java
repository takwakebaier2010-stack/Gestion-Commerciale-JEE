package tn.isgt.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import tn.isgt.model.Utilisateur;

/** Methodes communes a tous les servlets (utilisateur connecte, messages, affichage d'une JSP). */
public abstract class BaseServlet extends HttpServlet {

    protected Utilisateur utilisateur(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return (session == null) ? null : (Utilisateur) session.getAttribute("user");
    }

    protected int idUser(HttpServletRequest req) {
        Utilisateur u = utilisateur(req);
        return (u == null) ? 0 : u.getIdUtilisateur();
    }

    /** Message de succes affiche une fois en haut de la page suivante. */
    protected void succes(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashSucces", message);
    }

    /** Message d'erreur affiche une fois en haut de la page suivante. */
    protected void erreur(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashErreur", message);
    }

    /** Parametre texte nettoye (jamais null). */
    protected String param(HttpServletRequest req, String nom) {
        String v = req.getParameter(nom);
        return (v == null) ? "" : v.trim();
    }

    /** Parametre entier (0 si absent ou invalide). */
    protected int entier(HttpServletRequest req, String nom) {
        try {
            return Integer.parseInt(param(req, nom));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Transmet la requete a une JSP du dossier WEB-INF/jsp. */
    protected void afficher(HttpServletRequest req, HttpServletResponse resp, String vue, String titre, String menu)
            throws ServletException, IOException {
        req.setAttribute("titre", titre);
        req.setAttribute("menu", menu);
        req.getRequestDispatcher("/WEB-INF/jsp/" + vue + ".jsp").forward(req, resp);
    }

    protected void redirection(HttpServletRequest req, HttpServletResponse resp, String chemin) throws IOException {
        resp.sendRedirect(req.getContextPath() + chemin);
    }

    /** Probleme technique (base de donnees inaccessible, etc.). */
    protected void erreurTechnique(HttpServletRequest req, HttpServletResponse resp, SQLException e)
            throws ServletException, IOException {
        e.printStackTrace();
        req.setAttribute("messageErreur", e.getMessage());
        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        afficher(req, resp, "erreur", "Problème technique", "");
    }
}
