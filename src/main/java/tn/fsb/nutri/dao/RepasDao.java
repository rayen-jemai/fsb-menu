package tn.fsb.nutri.dao;

import tn.fsb.nutri.model.Repas;
import tn.fsb.nutri.util.DatabasePool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC repository for {@link Repas} persistence, search, filtering, and analytics.
 */
public class RepasDao {

    private static final String BASE_SELECT =
            "SELECT r.id, r.nom, r.category_id, c.name AS category_name, " +
            "r.glucides, r.proteines, r.lipides, r.image_url, r.description, " +
            "r.active, r.created_at, r.updated_at " +
            "FROM repas r JOIN categories c ON r.category_id = c.id";

    public List<Repas> findAll(boolean includeInactive) {
        return findFiltered(null, null, null, null, "name_asc", includeInactive);
    }

    public List<Repas> findFiltered(String search, String category, Double minCalories, Double maxCalories,
                                    String sortBy, boolean includeInactive) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (!includeInactive) {
            sql.append(" AND r.active = TRUE");
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (LOWER(r.nom) LIKE ? OR LOWER(COALESCE(r.description, '')) LIKE ?)");
            String pattern = "%" + search.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (category != null && !category.trim().isEmpty()) {
            sql.append(" AND LOWER(c.name) = LOWER(?)");
            params.add(category.trim());
        }
        if (minCalories != null) {
            sql.append(" AND (4.0 * r.glucides + 4.0 * r.proteines + 9.0 * r.lipides) >= ?");
            params.add(minCalories);
        }
        if (maxCalories != null) {
            sql.append(" AND (4.0 * r.glucides + 4.0 * r.proteines + 9.0 * r.lipides) <= ?");
            params.add(maxCalories);
        }

        sql.append(resolveOrderBy(sortBy));

        List<Repas> list = new ArrayList<>();
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Failed to query meals", e);
        }
    }

    public Repas findById(int id) {
        String sql = BASE_SELECT + " WHERE r.id = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find meal by id", e);
        }
    }

    public Repas create(Repas repas) {
        String sql = "INSERT INTO repas (nom, category_id, glucides, proteines, lipides, image_url, description, active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, repas.getNom());
            ps.setInt(2, repas.getCategoryId());
            ps.setDouble(3, repas.getGlucides());
            ps.setDouble(4, repas.getProteines());
            ps.setDouble(5, repas.getLipides());
            ps.setString(6, repas.getImageUrl());
            ps.setString(7, repas.getDescription());
            ps.setBoolean(8, repas.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    repas.setId(keys.getInt(1));
                }
            }
            return repas;
        } catch (SQLException e) {
            throw new DaoException("Failed to create meal", e);
        }
    }

    public void update(Repas repas) {
        String sql = "UPDATE repas SET nom = ?, category_id = ?, glucides = ?, proteines = ?, lipides = ?, " +
                     "image_url = ?, description = ?, active = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, repas.getNom());
            ps.setInt(2, repas.getCategoryId());
            ps.setDouble(3, repas.getGlucides());
            ps.setDouble(4, repas.getProteines());
            ps.setDouble(5, repas.getLipides());
            ps.setString(6, repas.getImageUrl());
            ps.setString(7, repas.getDescription());
            ps.setBoolean(8, repas.isActive());
            ps.setInt(9, repas.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to update meal", e);
        }
    }

    public void toggleActive(int id) {
        String sql = "UPDATE repas SET active = NOT active, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to toggle meal active state", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM repas WHERE id = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to delete meal", e);
        }
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM repas";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DaoException("Failed to count meals", e);
        }
    }

    public List<PopularMealStat> findTopPopular(int limit) {
        String sql = "SELECT r.id, r.nom, c.name AS category_name, COALESCE(SUM(ml.portions), 0) AS total_portions " +
                     "FROM repas r " +
                     "JOIN categories c ON r.category_id = c.id " +
                     "LEFT JOIN menu_lines ml ON ml.repas_id = r.id " +
                     "GROUP BY r.id, r.nom, c.name " +
                     "ORDER BY total_portions DESC, r.nom ASC LIMIT ?";
        List<PopularMealStat> stats = new ArrayList<>();
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.add(new PopularMealStat(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("category_name"),
                            rs.getInt("total_portions")
                    ));
                }
            }
            return stats;
        } catch (SQLException e) {
            throw new DaoException("Failed to fetch top popular meals", e);
        }
    }

    private String resolveOrderBy(String sortBy) {
        if (sortBy == null) {
            return " ORDER BY r.id ASC";
        }
        switch (sortBy) {
            case "cal_asc":
                return " ORDER BY (4.0 * r.glucides + 4.0 * r.proteines + 9.0 * r.lipides) ASC, r.nom ASC";
            case "cal_desc":
                return " ORDER BY (4.0 * r.glucides + 4.0 * r.proteines + 9.0 * r.lipides) DESC, r.nom ASC";
            case "prot_desc":
                return " ORDER BY r.proteines DESC, r.nom ASC";
            case "name_desc":
                return " ORDER BY r.nom DESC";
            case "name_asc":
                return " ORDER BY r.nom ASC";
            default:
                return " ORDER BY r.id ASC";
        }
    }

    private Repas mapRow(ResultSet rs) throws SQLException {
        Repas r = new Repas();
        r.setId(rs.getInt("id"));
        r.setNom(rs.getString("nom"));
        r.setCategoryId(rs.getInt("category_id"));
        r.setCategorie(rs.getString("category_name"));
        r.setGlucides(rs.getDouble("glucides"));
        r.setProteines(rs.getDouble("proteines"));
        r.setLipides(rs.getDouble("lipides"));
        r.setImageUrl(rs.getString("image_url"));
        r.setDescription(rs.getString("description"));
        r.setActive(rs.getBoolean("active"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        r.setUpdatedAt(rs.getTimestamp("updated_at"));
        return r;
    }

    /**
     * Lightweight projection for admin dashboard top meals.
     */
    public static class PopularMealStat {
        private final int id;
        private final String nom;
        private final String categorie;
        private final int totalPortions;

        public PopularMealStat(int id, String nom, String categorie, int totalPortions) {
            this.id = id;
            this.nom = nom;
            this.categorie = categorie;
            this.totalPortions = totalPortions;
        }

        public int getId() {
            return id;
        }

        public String getNom() {
            return nom;
        }

        public String getCategorie() {
            return categorie;
        }

        public int getTotalPortions() {
            return totalPortions;
        }
    }
}
