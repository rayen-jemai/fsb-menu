package tn.fsb.nutri.util;

import java.util.regex.Pattern;

/**
 * Server-side input validation and sanitization helpers.
 */
public final class InputValidator {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_.-]{3,30}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private InputValidator() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.length() <= 120 && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Enforces at least 8 characters, with at least one letter and one digit.
     */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 128) {
            return false;
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        return hasLetter && hasDigit;
    }

    public static Integer parsePositiveInt(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Double parseNonNegativeDouble(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            double val = Double.parseDouble(raw.trim().replace(',', '.'));
            return (!Double.isNaN(val) && !Double.isInfinite(val) && val >= 0.0) ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Double parsePositiveDouble(String raw) {
        Double val = parseNonNegativeDouble(raw);
        return (val != null && val > 0.0) ? val : null;
    }

    public static String sanitizeImageUrl(String raw) {
        String trimmed = trimToNull(raw);
        if (trimmed == null) {
            return null;
        }
        String lower = trimmed.toLowerCase();
        if (lower.startsWith("https://") || lower.startsWith("http://") || lower.startsWith("/")) {
            return trimmed.length() <= 500 ? trimmed : trimmed.substring(0, 500);
        }
        return null;
    }
}
