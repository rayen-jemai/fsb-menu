package tn.fsb.nutri.web;

import tn.fsb.nutri.model.Role;
import tn.fsb.nutri.model.User;
import tn.fsb.nutri.service.AdminService;
import tn.fsb.nutri.service.ServiceException;
import tn.fsb.nutri.util.InputValidator;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * User account management (role promotion/demotion, activation/suspension) for administrators.
 */
public class AdminUsersServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        WebUtils.consumeFlashMessages(req);
        req.setAttribute("users", adminService.listAllUsers());
        req.getRequestDispatcher("/WEB-INF/admin/users.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User currentAdmin = WebUtils.getCurrentUser(req);
        String action = req.getParameter("action");
        Integer targetId = InputValidator.parsePositiveInt(req.getParameter("userId"));

        try {
            if (targetId == null) {
                throw new ServiceException("Identifiant utilisateur invalide.");
            }
            if ("toggleActive".equals(action)) {
                adminService.toggleUserActive(currentAdmin.getId(), targetId);
                WebUtils.setFlashSuccess(req, "Statut du compte mis a jour.");
            } else if ("changeRole".equals(action)) {
                Role newRole = Role.fromString(req.getParameter("role"));
                adminService.changeUserRole(currentAdmin.getId(), targetId, newRole);
                WebUtils.setFlashSuccess(req, "Role de l'utilisateur mis a jour.");
            } else {
                throw new ServiceException("Action non reconnue.");
            }
        } catch (ServiceException e) {
            WebUtils.setFlashError(req, e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/admin/users");
    }
}
