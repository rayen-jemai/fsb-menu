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
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Protects authenticated routes and redirects unauthenticated users to /login.
 */
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        User user = WebUtils.getCurrentUser(req);
        if (user == null) {
            String target = req.getRequestURI();
            if (req.getQueryString() != null && !req.getQueryString().isEmpty()) {
                target += "?" + req.getQueryString();
            }
            String encoded = URLEncoder.encode(target, StandardCharsets.UTF_8.name());
            res.sendRedirect(req.getContextPath() + "/login?redirect=" + encoded);
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
