package tn.fsb.nutri.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * HikariCP connection pool manager supporting PostgreSQL, MySQL 8, and H2 embedded fallback.
 */
public final class DatabasePool {

    public enum Dialect {
        POSTGRESQL,
        MYSQL,
        H2
    }

    private static final Logger LOG = LoggerFactory.getLogger(DatabasePool.class);
    private static volatile HikariDataSource dataSource;
    private static volatile Dialect dialect = Dialect.H2;

    private DatabasePool() {
    }

    public static synchronized void init() {
        if (dataSource != null && !dataSource.isClosed()) {
            return;
        }

        String mode = EnvConfig.getDbMode();
        String url = EnvConfig.getDbUrl();
        String user = EnvConfig.getDbUser();
        String password = EnvConfig.getDbPassword();
        int poolSize = EnvConfig.getDbPoolSize();

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(poolSize);
        config.setMinimumIdle(Math.min(2, poolSize));
        config.setConnectionTimeout(10_000L);
        config.setIdleTimeout(300_000L);
        config.setMaxLifetime(1_200_000L);
        config.setPoolName("NutriTrackPool");

        if ("postgresql".equals(mode) || url.startsWith("jdbc:postgresql:")) {
            dialect = Dialect.POSTGRESQL;
            config.setDriverClassName("org.postgresql.Driver");
        } else if ("mysql".equals(mode) || url.startsWith("jdbc:mysql:")) {
            dialect = Dialect.MYSQL;
            config.setDriverClassName("com.mysql.cj.jdbc.Driver");
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        } else {
            dialect = Dialect.H2;
            config.setDriverClassName("org.h2.Driver");
        }

        LOG.info("Initializing HikariCP pool [dialect={}, url={}, poolSize={}]", dialect, maskUrl(url), poolSize);
        dataSource = new HikariDataSource(config);
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            init();
        }
        return dataSource.getConnection();
    }

    public static Dialect getDialect() {
        return dialect;
    }

    public static synchronized void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            LOG.info("Closing HikariCP connection pool.");
            dataSource.close();
            dataSource = null;
        }
    }

    private static String maskUrl(String url) {
        if (url == null) {
            return "";
        }
        return url.replaceAll("password=[^&;]+", "password=***");
    }
}
