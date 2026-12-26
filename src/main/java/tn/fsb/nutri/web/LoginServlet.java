package tn.fsb.nutri.web;

import tn.fsb.nutri.model.User;
import tn.fsb.nutri.service.AuthService;
import tn.fsb.nutri.service.ServiceException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Handles user login with session-fixation protection and post-login redirect.
 */
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (WebUtils.getCurrentUser(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/catalogue");
            return;
        }
        WebUtils.consumeFlashMessages(req);
        req.setAttribute("redirect", req.getParameter("redirect"));
        req.getRequestDispatcher("/WEB-INF/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String identifier = req.getParameter("login");
        String password = req.getParameter("password");
        String redirect = req.getParameter("redirect");

        try {
            User user = authService.authenticate(identifier, password);

            // Prevent session fixation by regenerating session ID on authentication
            HttpSession session = req.getSession(true);
            req.changeSessionId();
            WebUtils.setCurrentUser(session, user);
            WebUtils.setFlashSuccess(req, "Bienvenue, " + user.getDisplayName() + " !");

            if (WebUtils.isSafeRelativeRedirect(redirect, req.getContextPath())) {
                resp.sendRedirect(redirect);
            } else if (user.isAdmin()) {
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            } else {
                resp.sendRedirect(req.getContextPath() + "/catalogue");
            }
        } catch (ServiceException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("loginValue", identifier);
            req.setAttribute("redirect", redirect);
            req.getRequestDispatcher("/WEB-INF/login.jsp").forward(req, resp);
        }
    }
}
