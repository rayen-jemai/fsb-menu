package tn.fsb.nutri.web;

import tn.fsb.nutri.model.Menu;
import tn.fsb.nutri.model.NutritionGoal;
import tn.fsb.nutri.model.User;
import tn.fsb.nutri.service.BilanService;
import tn.fsb.nutri.service.MenuService;
import tn.fsb.nutri.service.ServiceException;
import tn.fsb.nutri.util.InputValidator;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Manages the authenticated user's personal daily menu and CSV export.
 */
public class MenuServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final MenuService menuService = new MenuService();
    private final BilanService bilanService = new BilanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = WebUtils.getCurrentUser(req);
        Menu menu = menuService.getUserMenu(currentUser.getId());
        req.getSession().setAttribute("menu", menu);

        if ("csv".equalsIgnoreCase(req.getParameter("export"))) {
            NutritionGoal goal = bilanService.getOrCreateGoal(currentUser.getId());
            String csv = menuService.exportCsv(menu, goal);
            resp.setContentType("text/csv; charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"mon-menu-nutritrack.csv\"");
            PrintWriter out = resp.getWriter();
            out.write('\uFEFF'); // UTF-8 BOM for Excel compatibility
            out.write(csv);
            out.flush();
            return;
        }

        WebUtils.consumeFlashMessages(req);
        NutritionGoal goal = bilanService.getOrCreateGoal(currentUser.getId());
        req.setAttribute("goal", goal);
        req.getRequestDispatcher("/WEB-INF/menu.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = WebUtils.getCurrentUser(req);
        String action = req.getParameter("action");

        try {
            if ("ajouter".equals(action)) {
                Integer repasId = InputValidator.parsePositiveInt(req.getParameter("id"));
                Integer portions = InputValidator.parsePositiveInt(req.getParameter("portions"));
                if (repasId == null || portions == null) {
                    throw new ServiceException("Parametres invalides pour l'ajout au menu.");
                }
                Menu updated = menuService.addMeal(currentUser.getId(), repasId, portions);
                req.getSession().setAttribute("menu", updated);
                WebUtils.setFlashSuccess(req, "Repas ajoute a votre menu.");
            } else if ("modifier".equals(action)) {
                Integer repasId = InputValidator.parsePositiveInt(req.getParameter("id"));
                Integer portions = parseNonNegativeInt(req.getParameter("portions"));
                if (repasId == null || portions == null) {
                    throw new ServiceException("Quantite invalide.");
                }
                Menu updated = menuService.updatePortions(currentUser.getId(), repasId, portions);
                req.getSession().setAttribute("menu", updated);
                WebUtils.setFlashSuccess(req, "Quantite mise a jour.");
            } else if ("retirer".equals(action)) {
                Integer repasId = InputValidator.parsePositiveInt(req.getParameter("id"));
                if (repasId == null) {
                    throw new ServiceException("Identifiant de repas invalide.");
                }
                Menu updated = menuService.removeMeal(currentUser.getId(), repasId);
                req.getSession().setAttribute("menu", updated);
                WebUtils.setFlashSuccess(req, "Repas retire du menu.");
            } else if ("vider".equals(action)) {
                Menu updated = menuService.clearMenu(currentUser.getId());
                req.getSession().setAttribute("menu", updated);
                WebUtils.setFlashSuccess(req, "Votre menu a ete vide.");
            } else {
                throw new ServiceException("Action non reconnue.");
            }
        } catch (ServiceException e) {
            WebUtils.setFlashError(req, e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/menu");
    }

    private Integer parseNonNegativeInt(String raw) {
        if (InputValidator.isBlank(raw)) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val >= 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
