package tn.isgt.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import tn.isgt.dao.CommandeDAO;
import tn.isgt.dao.StatsDAO;
import tn.isgt.model.Commande;

@WebServlet("/dashboard")
public class DashboardServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("stats", new StatsDAO().calculer());
            List<Commande> toutes = new CommandeDAO().lister("", "", null, null, 0);
            req.setAttribute("dernieres", toutes.size() > 5 ? toutes.subList(0, 5) : toutes);
            afficher(req, resp, "dashboard", "Tableau de bord", "dashboard");
        } catch (SQLException e) {
            erreurTechnique(req, resp, e);
        }
    }
}
