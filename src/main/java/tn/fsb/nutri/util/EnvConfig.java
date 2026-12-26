package tn.fsb.nutri.util;

/**
 * Reads runtime configuration from environment variables with JVM system property fallbacks.
 */
public final class EnvConfig {

    private static final String DEFAULT_H2_URL =
            "jdbc:h2:mem:nutri_db;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";

    private EnvConfig() {
    }

    public static String get(String envKey, String sysPropKey, String defaultValue) {
        String val = System.getenv(envKey);
        if (val != null && !val.trim().isEmpty()) {
            return val.trim();
        }
        if (sysPropKey != null) {
            val = System.getProperty(sysPropKey);
            if (val != null && !val.trim().isEmpty()) {
                return val.trim();
            }
        }
        val = System.getProperty(envKey);
        if (val != null && !val.trim().isEmpty()) {
            return val.trim();
        }
        return defaultValue;
    }

    public static String getDbMode() {
        String explicit = get("DB_MODE", "db.mode", "");
        if (!explicit.isEmpty()) {
            return explicit.toLowerCase();
        }
        String url = get("DB_URL", "db.url", "");
        if (url.isEmpty()) {
            return "h2";
        }
        if (url.startsWith("jdbc:postgresql:")) {
            return "postgresql";
        }
        if (url.startsWith("jdbc:mysql:")) {
            return "mysql";
        }
        return "h2";
    }

    public static String getDbUrl() {
        String url = get("DB_URL", "db.url", "");
        if (!url.isEmpty() && !"h2".equals(get("DB_MODE", "db.mode", ""))) {
            return url;
        }
        return DEFAULT_H2_URL;
    }

    public static String getDbUser() {
        String user = get("DB_USER", "db.user", "");
        if (!user.isEmpty()) {
            return user;
        }
        return "h2".equals(getDbMode()) ? "sa" : "nutri";
    }

    public static String getDbPassword() {
        return get("DB_PASSWORD", "db.password", "");
    }

    public static int getDbPoolSize() {
        String raw = get("DB_POOL_SIZE", "db.pool.size", "10");
        try {
            int size = Integer.parseInt(raw);
            return size > 0 ? size : 10;
        } catch (NumberFormatException e) {
            return 10;
        }
    }
}
