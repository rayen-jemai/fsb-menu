package tn.fsb.nutri.web;

import tn.fsb.nutri.model.Repas;
import tn.fsb.nutri.service.CatalogueService;
import tn.fsb.nutri.util.InputValidator;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Displays detailed nutritional breakdown for a single meal.
 */
public class DetailServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CatalogueService catalogueService = new CatalogueService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        WebUtils.consumeFlashMessages(req);
        Integer id = InputValidator.parsePositiveInt(req.getParameter("id"));
        if (id == null) {
            req.setAttribute("erreur", "Identifiant de repas invalide ou manquant.");
            req.getRequestDispatcher("/WEB-INF/detail.jsp").forward(req, resp);
            return;
        }

        Repas repas = catalogueService.getMealById(id, false);
        if (repas == null) {
            req.setAttribute("erreur", "Le repas demande est introuvable ou indisponible.");
        } else {
            req.setAttribute("repas", repas);
        }
        req.getRequestDispatcher("/WEB-INF/detail.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Methode POST non autorisee sur /detail.");
    }
}
