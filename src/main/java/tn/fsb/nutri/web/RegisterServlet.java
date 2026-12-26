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
 * Handles new user registration (always assigns Role.USER).
 */
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (WebUtils.getCurrentUser(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/catalogue");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String email = req.getParameter("email");
        String displayName = req.getParameter("displayName");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        try {
            User user = authService.register(username, email, displayName, password, confirmPassword);
            HttpSession session = req.getSession(true);
            req.changeSessionId();
            WebUtils.setCurrentUser(session, user);
            WebUtils.setFlashSuccess(req, "Compte cree avec succes ! Bienvenue sur NutriTrack.");
            resp.sendRedirect(req.getContextPath() + "/catalogue");
        } catch (ServiceException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("usernameValue", username);
            req.setAttribute("emailValue", email);
            req.setAttribute("displayNameValue", displayName);
            req.getRequestDispatcher("/WEB-INF/register.jsp").forward(req, resp);
        }
    }
}
