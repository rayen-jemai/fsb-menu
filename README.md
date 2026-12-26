# NutriTrack — Meal Catalogue & Nutritional Assessment

**NutriTrack** is a production-ready **Java EE 8 (Apache Tomcat 9 / `javax.*`)** web application for browsing nutritional meal catalogues, composing daily menus, and evaluating macronutrient intake against personal daily goals.

---

## 1. Architecture Overview

The application is structured into clean, decoupled layers under `tn.fsb.nutri`:

- **`model`**: Domain entities (`User`, `Role`, `Category`, `Repas`, `Menu`, `LigneMenu`, `NutritionGoal`, `DailyLog`).
- **`dao`**: JDBC repositories using **HikariCP** connection pooling and `PreparedStatement` exclusively (zero SQL injection).
- **`service`**: Business logic, server-side validation, BCrypt authentication, CSV export, and nutrition calculations.
- **`web`**: Servlet 4.0 controllers (`CatalogueServlet`, `DetailServlet`, `MenuServlet`, `BilanServlet`, `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ProfileServlet`, `AdminDashboardServlet`, `AdminRepasServlet`, `AdminUsersServlet`), security filters (`SecurityHeadersFilter`, `CsrfFilter`, `AuthFilter`, `AdminFilter`), and `AppInitListener`.
- **`util`**: `DatabasePool`, `EnvConfig`, `PasswordHasher` (jBCrypt), `InputValidator`.
- **`tags`**: Custom JSP Tag Library (`nutri.tld` -> `<nut:date />`, `<nut:majuscules>`, `<nut:energie>`, `<nut:niveau>`).

### Database ER Diagram

```mermaid
erDiagram
    users ||--o{ menus : "owns"
    users ||--|| nutrition_goals : "has"
    users ||--o{ daily_logs : "tracks"
    categories ||--o{ repas : "classifies"
    menus ||--o{ menu_lines : "contains"
    repas ||--o{ menu_lines : "referenced_in"

    users {
        int id PK
        string username UK
        string email UK
        string display_name
        string password_hash
        string role
        boolean active
    }
    categories {
        int id PK
        string name UK
        string slug UK
    }
    repas {
        int id PK
        string nom
        int category_id FK
        double glucides
        double proteines
        double lipides
        boolean active
    }
    menus {
        int id PK
        int user_id FK
        string nom
        date menu_date
    }
    menu_lines {
        int id PK
        int menu_id FK
        int repas_id FK
        int portions
    }
    nutrition_goals {
        int id PK
        int user_id FK
        double target_calories
        double target_proteines
        double target_glucides
        double target_lipides
    }
    daily_logs {
        int id PK
        int user_id FK
        date log_date
        double total_calories
    }
```

---

## 2. Environment Variables Reference

See `.env.example` for a ready-to-use template:

| Variable | Description | Default (Zero-Config Dev) |
|---|---|---|
| `DB_MODE` | `postgresql`, `mysql`, or `h2` | `h2` |
| `DB_URL` | JDBC connection URL | `jdbc:h2:mem:nutri_db;MODE=PostgreSQL;...` |
| `DB_USER` | Database username | `sa` (H2) / `nutri` |
| `DB_PASSWORD` | Database password | `""` |
| `DB_POOL_SIZE` | HikariCP max pool size | `10` |
| `SEED_ADMIN_PASSWORD` | Initial admin password on empty DB | `Admin@2026!` |
| `SEED_USER_PASSWORD` | Initial demo user password on empty DB | `User@2026!` |

---

## 3. Default Seeded Credentials

On first startup against an empty database, `AppInitListener` runs `schema.sql`, `seed.sql` (all 13 meals), and creates two BCrypt-hashed accounts:

| Role | Username | Email | Default Password |
|---|---|---|---|
| `ADMIN` | `admin` | `admin@nutritrack.tn` | `Admin@2026!` |
| `USER` | `etudiant` | `etudiant@fsb.tn` | `User@2026!` |

> **Security Warning:** Change these default passwords immediately in production!

---

## 4. Local Setup Guide

### Option A: One-Command Docker Compose (Tomcat 9 + PostgreSQL 16)
```bash
docker compose up --build
```
Open `http://localhost:8080/` in your browser.

### Option B: Eclipse IDE + Apache Tomcat 9 (Zero-Config H2 Fallback)
1. **File > Import... > Maven > Existing Maven Projects** and select this folder.
2. Run `mvn clean package` (or **Run As > Maven build...** with goal `clean package`).
3. Add **Apache Tomcat v9.0** in the **Servers** view (JDK 11), add `meal-catalogue` to the server, and start it.
4. Open `http://localhost:8080/meal-catalogue/` (automatically uses embedded H2 when `DB_URL` is not set).

---

## 5. Production Deployment

See [DEPLOYMENT.md](DEPLOYMENT.md) for complete step-by-step instructions for **Ubuntu VPS (Tomcat 9 + PostgreSQL + Nginx + Let's Encrypt HTTPS)**, **Render/Railway PaaS**, and the **Production Operations Checklist**.
