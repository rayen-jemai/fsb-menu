-- ============================================================================
-- NutriTrack Database Schema (MySQL 8+)
-- ============================================================================

CREATE TABLE IF NOT EXISTS users (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    email           VARCHAR(120) NOT NULL UNIQUE,
    display_name    VARCHAR(100) NOT NULL,
    password_hash   VARCHAR(100) NOT NULL,
    role            VARCHAR(20)  NOT NULL DEFAULT 'USER',
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN'))
);

CREATE TABLE IF NOT EXISTS categories (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(60)  NOT NULL UNIQUE,
    slug            VARCHAR(60)  NOT NULL UNIQUE,
    description     VARCHAR(255),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS repas (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nom             VARCHAR(120) NOT NULL,
    category_id     INT          NOT NULL,
    glucides        DOUBLE       NOT NULL DEFAULT 0,
    proteines       DOUBLE       NOT NULL DEFAULT 0,
    lipides         DOUBLE       NOT NULL DEFAULT 0,
    image_url       VARCHAR(500),
    description     VARCHAR(500),
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_repas_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE RESTRICT,
    CONSTRAINT chk_repas_macros CHECK (glucides >= 0 AND proteines >= 0 AND lipides >= 0)
);

CREATE INDEX idx_repas_category ON repas (category_id);
CREATE INDEX idx_repas_active ON repas (active);

CREATE TABLE IF NOT EXISTS menus (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT          NOT NULL,
    nom             VARCHAR(100) NOT NULL DEFAULT 'Menu du jour',
    menu_date       DATE         NOT NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_menus_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_menus_user_date ON menus (user_id, menu_date);

CREATE TABLE IF NOT EXISTS menu_lines (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    menu_id         INT          NOT NULL,
    repas_id        INT          NOT NULL,
    portions        INT          NOT NULL DEFAULT 1,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_menulines_menu  FOREIGN KEY (menu_id)  REFERENCES menus (id) ON DELETE CASCADE,
    CONSTRAINT fk_menulines_repas FOREIGN KEY (repas_id) REFERENCES repas (id) ON DELETE CASCADE,
    CONSTRAINT uq_menu_repas UNIQUE (menu_id, repas_id),
    CONSTRAINT chk_portions_positive CHECK (portions > 0 AND portions <= 50)
);

CREATE TABLE IF NOT EXISTS nutrition_goals (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    user_id          INT       NOT NULL UNIQUE,
    target_calories  DOUBLE    NOT NULL DEFAULT 2000.0,
    target_proteines DOUBLE    NOT NULL DEFAULT 120.0,
    target_glucides  DOUBLE    NOT NULL DEFAULT 250.0,
    target_lipides   DOUBLE    NOT NULL DEFAULT 65.0,
    updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_goals_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_goals_positive CHECK (
        target_calories > 0 AND target_proteines >= 0 AND target_glucides >= 0 AND target_lipides >= 0
    )
);

CREATE TABLE IF NOT EXISTS daily_logs (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT       NOT NULL,
    log_date        DATE      NOT NULL,
    total_calories  DOUBLE    NOT NULL DEFAULT 0,
    total_glucides  DOUBLE    NOT NULL DEFAULT 0,
    total_proteines DOUBLE    NOT NULL DEFAULT 0,
    total_lipides   DOUBLE    NOT NULL DEFAULT 0,
    notes           VARCHAR(500),
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_logs_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_daily_log_user_date UNIQUE (user_id, log_date)
);
