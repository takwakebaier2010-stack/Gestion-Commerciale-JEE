package tn.isgt.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import tn.isgt.dao.HistoriqueDAO;

@WebServlet("/historique")
public class HistoriqueServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("operations", new HistoriqueDAO().lister(200));
            afficher(req, resp, "historique", "Historique des opérations", "historique");
        } catch (SQLException e) {
            erreurTechnique(req, resp, e);
        }
    }
}
