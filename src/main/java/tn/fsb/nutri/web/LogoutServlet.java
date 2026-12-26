package tn.fsb.nutri.web;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Cleanly invalidates the user's HTTP session and redirects to /catalogue.
 */
public class LogoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        invalidateAndRedirect(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        invalidateAndRedirect(req, resp);
    }

    private void invalidateAndRedirect(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        WebUtils.setFlashSuccess(req, "Vous avez ete deconnecte avec succes.");
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}
