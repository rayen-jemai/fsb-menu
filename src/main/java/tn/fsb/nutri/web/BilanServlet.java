package tn.fsb.nutri.web;

import tn.fsb.nutri.model.Menu;
import tn.fsb.nutri.model.NutritionGoal;
import tn.fsb.nutri.model.User;
import tn.fsb.nutri.service.BilanService;
import tn.fsb.nutri.service.MenuService;
import tn.fsb.nutri.tags.NutriUtils;
import tn.fsb.nutri.util.InputValidator;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Evaluates the authenticated user's daily nutritional balance against their personal goals.
 */
public class BilanServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final MenuService menuService = new MenuService();
    private final BilanService bilanService = new BilanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        renderBilan(req, resp, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Double customObjective = InputValidator.parsePositiveDouble(req.getParameter("objectif"));
        if (customObjective == null) {
            req.setAttribute("erreur", "Veuillez saisir un objectif calorique strictement positif.");
        }
        renderBilan(req, resp, customObjective);
    }

    private void renderBilan(HttpServletRequest req, HttpServletResponse resp, Double overrideObjective)
            throws ServletException, IOException {
        WebUtils.consumeFlashMessages(req);
        User currentUser = WebUtils.getCurrentUser(req);
        Menu menu = menuService.getUserMenu(currentUser.getId());
        req.getSession().setAttribute("menu", menu);

        NutritionGoal goal = bilanService.getOrCreateGoal(currentUser.getId());
        double objectifCalories = overrideObjective != null ? overrideObjective : goal.getTargetCalories();

        if (!menu.isVide()) {
            bilanService.recordDailySnapshot(currentUser.getId(), menu);
        }

        double totalCalories = menu.getTotalCalories();
        String verdict = NutriUtils.evaluerNiveau(totalCalories, objectifCalories);

        req.setAttribute("goal", goal);
        req.setAttribute("objectif", objectifCalories);
        req.setAttribute("totalCalories", totalCalories);
        req.setAttribute("totalGlucides", menu.getTotalGlucides());
        req.setAttribute("totalProteines", menu.getTotalProteines());
        req.setAttribute("totalLipides", menu.getTotalLipides());
        req.setAttribute("verdict", verdict);
        req.setAttribute("recentLogs", bilanService.getRecentLogs(currentUser.getId(), 7));

        req.getRequestDispatcher("/WEB-INF/bilan.jsp").forward(req, resp);
    }
}
