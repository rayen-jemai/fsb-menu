package tn.fsb.nutri.web;

import tn.fsb.nutri.model.Category;
import tn.fsb.nutri.model.Repas;
import tn.fsb.nutri.service.CatalogueService;
import tn.fsb.nutri.util.InputValidator;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Public meal catalogue with live search, category chips, calorie range filter, and sorting.
 */
public class CatalogueServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CatalogueService catalogueService = new CatalogueService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        handleCatalogue(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        handleCatalogue(req, resp);
    }

    private void handleCatalogue(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        WebUtils.consumeFlashMessages(req);

        String search = InputValidator.trimToNull(req.getParameter("q"));
        String categorie = InputValidator.trimToNull(req.getParameter("categorie"));
        Double minCal = InputValidator.parseNonNegativeDouble(req.getParameter("minCal"));
        Double maxCal = InputValidator.parseNonNegativeDouble(req.getParameter("maxCal"));
        String sort = InputValidator.trimToNull(req.getParameter("sort"));

        List<Repas> repasList = catalogueService.searchMeals(search, categorie, minCal, maxCal, sort, false);
        List<Category> categories = catalogueService.getAllCategories();

        req.setAttribute("repas", repasList);
        req.setAttribute("categories", categories);
        req.setAttribute("selectedCategorie", categorie);
        req.setAttribute("searchQuery", search);
        req.setAttribute("minCal", req.getParameter("minCal"));
        req.setAttribute("maxCal", req.getParameter("maxCal"));
        req.setAttribute("selectedSort", sort != null ? sort : "name_asc");

        req.getRequestDispatcher("/WEB-INF/catalogue.jsp").forward(req, resp);
    }
}
