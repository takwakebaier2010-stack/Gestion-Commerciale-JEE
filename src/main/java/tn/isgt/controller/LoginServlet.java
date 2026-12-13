package tn.isgt.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import tn.isgt.dao.HistoriqueDAO;
import tn.isgt.dao.UtilisateurDAO;
import tn.isgt.model.Utilisateur;

@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (utilisateur(req) != null) {
            redirection(req, resp, "/dashboard");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = param(req, "email");
        String motDePasse = req.getParameter("motDePasse");
        try {
            Utilisateur u = new UtilisateurDAO().authentifier(email, motDePasse == null ? "" : motDePasse);
            if (u == null) {
                req.setAttribute("message", "Email ou mot de passe incorrect.");
                req.setAttribute("email", email);
                req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
                return;
            }
            // On cree une nouvelle session pour l'utilisateur connecte
            req.getSession().invalidate();
            HttpSession session = req.getSession(true);
            session.setAttribute("user", u);
            session.setMaxInactiveInterval(30 * 60);
            HistoriqueDAO.ajouter(u.getIdUtilisateur(), "CONNEXION", "Connexion de " + u.getEmail());
            redirection(req, resp, "/dashboard");
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("message", "Connexion à la base impossible : " + e.getMessage());
            req.setAttribute("email", email);
            req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
        }
    }
}
