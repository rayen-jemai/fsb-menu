package tn.fsb.nutri.web;

import tn.fsb.nutri.model.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Shared servlet/session helpers.
 */
public final class WebUtils {

    public static final String SESSION_USER = "utilisateurObj";
    public static final String SESSION_USERNAME = "utilisateur";
    public static final String SESSION_CSRF = "csrfToken";
    public static final String FLASH_SUCCESS = "flashSuccess";
    public static final String FLASH_ERROR = "flashError";

    private WebUtils() {
    }

    public static User getCurrentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute(SESSION_USER);
        return (obj instanceof User) ? (User) obj : null;
    }

    public static void setCurrentUser(HttpSession session, User user) {
        session.setAttribute(SESSION_USER, user);
        session.setAttribute(SESSION_USERNAME, user.getUsername());
    }

    public static void setFlashSuccess(HttpServletRequest req, String message) {
        req.getSession(true).setAttribute(FLASH_SUCCESS, message);
    }

    public static void setFlashError(HttpServletRequest req, String message) {
        req.getSession(true).setAttribute(FLASH_ERROR, message);
    }

    public static void consumeFlashMessages(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        Object success = session.getAttribute(FLASH_SUCCESS);
        if (success != null) {
            req.setAttribute(FLASH_SUCCESS, success);
            session.removeAttribute(FLASH_SUCCESS);
        }
        Object error = session.getAttribute(FLASH_ERROR);
        if (error != null) {
            req.setAttribute(FLASH_ERROR, error);
            session.removeAttribute(FLASH_ERROR);
        }
    }

    public static boolean isSafeRelativeRedirect(String target, String contextPath) {
        if (target == null || target.isEmpty()) {
            return false;
        }
        if (target.startsWith("http://") || target.startsWith("https://") || target.startsWith("//")) {
            return false;
        }
        return target.startsWith(contextPath + "/") || target.startsWith("/");
    }
}
