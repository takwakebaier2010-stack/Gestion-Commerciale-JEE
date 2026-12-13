package tn.isgt.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import tn.isgt.model.Utilisateur;
import tn.isgt.util.Droits;

/**
 * Filtre applique a TOUTES les requetes :
 * 1) l'utilisateur doit etre connecte (sinon redirection vers /login) ;
 * 2) son profil doit avoir le droit d'acceder au module demande (sinon page "acces refuse").
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;
        request.setCharacterEncoding("UTF-8");

        String chemin = request.getServletPath();   // ex : /clients

        // Pages accessibles sans connexion : login et feuille de style
        if (chemin.equals("/login") || chemin.startsWith("/css")) {
            chain.doFilter(req, resp);
            return;
        }

        HttpSession session = request.getSession(false);
        Utilisateur user = (session == null) ? null : (Utilisateur) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Module = premier mot du chemin (/commandes -> commandes)
        String module = chemin.length() > 1 ? chemin.substring(1) : "dashboard";
        if (module.equals("logout") || module.equals("index.jsp")) {
            chain.doFilter(req, resp);
            return;
        }

        // Une requete "d'ecriture" = POST, ou formulaire de creation / modification
        String action = request.getParameter("action");
        boolean ecriture = request.getMethod().equals("POST")
                || "nouveau".equals(action) || "modifier".equals(action);

        if (!Droits.autorise(user, module, ecriture)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("titre", "Accès refusé");
            request.setAttribute("menu", "");
            request.getRequestDispatcher("/WEB-INF/jsp/acces-refuse.jsp").forward(req, resp);
            return;
        }
        chain.doFilter(req, resp);
    }
}
