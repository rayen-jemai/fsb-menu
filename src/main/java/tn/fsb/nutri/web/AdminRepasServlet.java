package tn.fsb.nutri.web;

import tn.fsb.nutri.model.Repas;
import tn.fsb.nutri.service.CatalogueService;
import tn.fsb.nutri.service.ServiceException;
import tn.fsb.nutri.util.InputValidator;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Full CRUD management of catalogue meals for administrators.
 */
public class AdminRepasServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CatalogueService catalogueService = new CatalogueService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        WebUtils.consumeFlashMessages(req);

        Integer editId = InputValidator.parsePositiveInt(req.getParameter("edit"));
        if (editId != null) {
            Repas editMeal = catalogueService.getMealById(editId, true);
            req.setAttribute("editMeal", editMeal);
        }

        req.setAttribute("repasList", catalogueService.searchMeals(null, null, null, null, "name_asc", true));
        req.setAttribute("categories", catalogueService.getAllCategories());
        req.getRequestDispatcher("/WEB-INF/admin/repas.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");

        try {
            if ("save".equals(action)) {
                Integer id = InputValidator.parsePositiveInt(req.getParameter("id"));
                String nom = req.getParameter("nom");
                Integer categoryId = InputValidator.parsePositiveInt(req.getParameter("categoryId"));
                Double glucides = InputValidator.parseNonNegativeDouble(req.getParameter("glucides"));
                Double proteines = InputValidator.parseNonNegativeDouble(req.getParameter("proteines"));
                Double lipides = InputValidator.parseNonNegativeDouble(req.getParameter("lipides"));
                String imageUrl = req.getParameter("imageUrl");
                String description = req.getParameter("description");
                boolean active = "on".equals(req.getParameter("active")) || "true".equals(req.getParameter("active"));

                if (categoryId == null || glucides == null || proteines == null || lipides == null) {
                    throw new ServiceException("Veuillez verifier la categorie et les valeurs nutritionnelles.");
                }

                catalogueService.saveMeal(id, nom, categoryId, glucides, proteines, lipides, imageUrl, description, active);
                WebUtils.setFlashSuccess(req, id == null ? "Nouveau repas ajoute au catalogue." : "Repas mis a jour.");
            } else if ("toggle".equals(action)) {
                Integer id = InputValidator.parsePositiveInt(req.getParameter("id"));
                if (id == null) {
                    throw new ServiceException("Identifiant de repas invalide.");
                }
                catalogueService.toggleActive(id);
                WebUtils.setFlashSuccess(req, "Statut du repas modifie.");
            } else if ("delete".equals(action)) {
                Integer id = InputValidator.parsePositiveInt(req.getParameter("id"));
                if (id == null) {
                    throw new ServiceException("Identifiant de repas invalide.");
                }
                catalogueService.deleteMeal(id);
                WebUtils.setFlashSuccess(req, "Repas supprime definitivement.");
            } else {
                throw new ServiceException("Action non reconnue.");
            }
        } catch (ServiceException e) {
            WebUtils.setFlashError(req, e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/admin/repas");
    }
}
