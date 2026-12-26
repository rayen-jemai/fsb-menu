package tn.fsb.nutri.web;

import tn.fsb.nutri.model.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Restricts /admin/* routes strictly to users with the ADMIN role.
 */
public class AdminFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        User user = WebUtils.getCurrentUser(req);
        if (user == null || !user.isAdmin()) {
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("erreur", "Acces refuse : cette section est reservee aux administrateurs.");
            req.getRequestDispatcher("/WEB-INF/errors/403.jsp").forward(req, res);
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
