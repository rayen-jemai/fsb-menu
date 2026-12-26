package tn.fsb.nutri.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tn.fsb.nutri.dao.CategoryDao;
import tn.fsb.nutri.dao.NutritionGoalDao;
import tn.fsb.nutri.dao.UserDao;
import tn.fsb.nutri.model.NutritionGoal;
import tn.fsb.nutri.model.Role;
import tn.fsb.nutri.model.User;
import tn.fsb.nutri.util.DatabasePool;
import tn.fsb.nutri.util.EnvConfig;
import tn.fsb.nutri.util.PasswordHasher;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Initializes the HikariCP database pool, creates schema idempotently, and seeds initial data.
 */
public class AppInitListener implements ServletContextListener {

    private static final Logger LOG = LoggerFactory.getLogger(AppInitListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        DatabasePool.init();
        String schemaResource = DatabasePool.getDialect() == DatabasePool.Dialect.MYSQL
                ? "/db/schema-mysql.sql"
                : "/db/schema.sql";

        try {
            executeSqlScript(schemaResource);

            CategoryDao categoryDao = new CategoryDao();
            if (categoryDao.countAll() == 0) {
                LOG.info("Database is empty; running initial meal seed script.");
                executeSqlScript("/db/seed.sql");
            }

            seedDefaultUsersIfEmpty();
            LOG.info("NutriTrack application initialization completed successfully.");
        } catch (Exception e) {
            LOG.error("Failed to initialize database schema/seed data", e);
            throw new IllegalStateException("Database initialization failed", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DatabasePool.close();
    }

    private void seedDefaultUsersIfEmpty() {
        UserDao userDao = new UserDao();
        if (userDao.countAll() > 0) {
            return;
        }

        NutritionGoalDao goalDao = new NutritionGoalDao();

        String adminPass = EnvConfig.get("SEED_ADMIN_PASSWORD", "seed.admin.password", "Admin@2026!");
        String userPass = EnvConfig.get("SEED_USER_PASSWORD", "seed.user.password", "User@2026!");

        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@nutritrack.tn");
        admin.setDisplayName("Administrateur NutriTrack");
        admin.setPasswordHash(PasswordHasher.hash(adminPass));
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        admin = userDao.create(admin);
        goalDao.upsert(new NutritionGoal(admin.getId()));

        User demoUser = new User();
        demoUser.setUsername("etudiant");
        demoUser.setEmail("etudiant@fsb.tn");
        demoUser.setDisplayName("Etudiant Demo");
        demoUser.setPasswordHash(PasswordHasher.hash(userPass));
        demoUser.setRole(Role.USER);
        demoUser.setActive(true);
        demoUser = userDao.create(demoUser);
        goalDao.upsert(new NutritionGoal(demoUser.getId()));

        LOG.info("Seeded default ADMIN ('admin') and USER ('etudiant') accounts.");
    }

    private void executeSqlScript(String resourcePath) throws IOException, SQLException {
        try (InputStream is = AppInitListener.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IOException("SQL script not found on classpath: " + resourcePath);
            }
            StringBuilder script = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.startsWith("--") || trimmed.isEmpty()) {
                        continue;
                    }
                    script.append(line).append('\n');
                }
            }

            String[] statements = script.toString().split(";");
            try (Connection conn = DatabasePool.getConnection();
                 Statement stmt = conn.createStatement()) {
                for (String raw : statements) {
                    String sql = raw.trim();
                    if (!sql.isEmpty()) {
                        stmt.execute(sql);
                    }
                }
            }
        }
    }
}
