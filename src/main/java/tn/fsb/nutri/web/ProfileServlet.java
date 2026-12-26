package tn.fsb.nutri.web;

import tn.fsb.nutri.model.NutritionGoal;
import tn.fsb.nutri.model.User;
import tn.fsb.nutri.service.AuthService;
import tn.fsb.nutri.service.BilanService;
import tn.fsb.nutri.service.ServiceException;
import tn.fsb.nutri.util.InputValidator;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Manages user profile, password change, and personal daily nutrition goals.
 */
public class ProfileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final AuthService authService = new AuthService();
    private final BilanService bilanService = new BilanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        WebUtils.consumeFlashMessages(req);
        User currentUser = WebUtils.getCurrentUser(req);
        NutritionGoal goal = bilanService.getOrCreateGoal(currentUser.getId());
        req.setAttribute("goal", goal);
        req.getRequestDispatcher("/WEB-INF/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = WebUtils.getCurrentUser(req);
        String action = req.getParameter("action");

        try {
            if ("updateProfile".equals(action)) {
                User updated = authService.updateProfile(
                        currentUser.getId(),
                        req.getParameter("displayName"),
                        req.getParameter("email")
                );
                WebUtils.setCurrentUser(req.getSession(false), updated);
                WebUtils.setFlashSuccess(req, "Profil mis a jour avec succes.");
            } else if ("changePassword".equals(action)) {
                authService.changePassword(
                        currentUser.getId(),
                        req.getParameter("currentPassword"),
                        req.getParameter("newPassword"),
                        req.getParameter("confirmPassword")
                );
                WebUtils.setFlashSuccess(req, "Mot de passe modifie avec succes.");
            } else if ("updateGoals".equals(action)) {
                Double cal = InputValidator.parsePositiveDouble(req.getParameter("targetCalories"));
                Double prot = InputValidator.parseNonNegativeDouble(req.getParameter("targetProteines"));
                Double gluc = InputValidator.parseNonNegativeDouble(req.getParameter("targetGlucides"));
                Double lip = InputValidator.parseNonNegativeDouble(req.getParameter("targetLipides"));
                if (cal == null || prot == null || gluc == null || lip == null) {
                    throw new ServiceException("Veuillez saisir des valeurs numeriques valides pour vos objectifs.");
                }
                bilanService.saveGoal(currentUser.getId(), cal, prot, gluc, lip);
                WebUtils.setFlashSuccess(req, "Objectifs nutritionnels enregistres.");
            } else {
                throw new ServiceException("Action non reconnue.");
            }
        } catch (ServiceException e) {
            WebUtils.setFlashError(req, e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/profile");
    }
}
