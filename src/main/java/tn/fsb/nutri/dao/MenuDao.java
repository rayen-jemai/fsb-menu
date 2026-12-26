package tn.fsb.nutri.dao;

import tn.fsb.nutri.model.LigneMenu;
import tn.fsb.nutri.model.Menu;
import tn.fsb.nutri.model.Repas;
import tn.fsb.nutri.util.DatabasePool;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * JDBC repository for user {@link Menu} and {@link LigneMenu} persistence.
 */
public class MenuDao {

    public Menu findOrCreateCurrentMenu(int userId) {
        Date today = Date.valueOf(LocalDate.now());
        String selectSql = "SELECT id, user_id, nom, menu_date FROM menus " +
                           "WHERE user_id = ? AND menu_date = ? ORDER BY id DESC LIMIT 1";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setInt(1, userId);
            ps.setDate(2, today);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Menu menu = new Menu();
                    menu.setId(rs.getInt("id"));
                    menu.setUserId(rs.getInt("user_id"));
                    menu.setNom(rs.getString("nom"));
                    menu.setMenuDate(rs.getDate("menu_date"));
                    menu.setLignes(findLinesByMenuId(conn, menu.getId()));
                    return menu;
                }
            }

            String insertSql = "INSERT INTO menus (user_id, nom, menu_date) VALUES (?, ?, ?)";
            try (PreparedStatement ins = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ins.setInt(1, userId);
                ins.setString(2, "Menu du jour");
                ins.setDate(3, today);
                ins.executeUpdate();
                Menu menu = new Menu();
                menu.setUserId(userId);
                menu.setNom("Menu du jour");
                menu.setMenuDate(today);
                try (ResultSet keys = ins.getGeneratedKeys()) {
                    if (keys.next()) {
                        menu.setId(keys.getInt(1));
                    }
                }
                return menu;
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to load or create menu for user", e);
        }
    }

    public void addOrIncrementLine(int menuId, int repasId, int portionsToAdd, int maxPortions) {
        String selectSql = "SELECT id, portions FROM menu_lines WHERE menu_id = ? AND repas_id = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setInt(1, menuId);
            ps.setInt(2, repasId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int lineId = rs.getInt("id");
                    int currentPortions = rs.getInt("portions");
                    int updated = Math.min(maxPortions, currentPortions + portionsToAdd);
                    String updateSql = "UPDATE menu_lines SET portions = ? WHERE id = ?";
                    try (PreparedStatement upd = conn.prepareStatement(updateSql)) {
                        upd.setInt(1, updated);
                        upd.setInt(2, lineId);
                        upd.executeUpdate();
                    }
                } else {
                    int capped = Math.min(maxPortions, portionsToAdd);
                    String insertSql = "INSERT INTO menu_lines (menu_id, repas_id, portions) VALUES (?, ?, ?)";
                    try (PreparedStatement ins = conn.prepareStatement(insertSql)) {
                        ins.setInt(1, menuId);
                        ins.setInt(2, repasId);
                        ins.setInt(3, capped);
                        ins.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to add meal to menu", e);
        }
    }

    public void setLinePortions(int menuId, int repasId, int portions) {
        if (portions <= 0) {
            removeLine(menuId, repasId);
            return;
        }
        String sql = "UPDATE menu_lines SET portions = ? WHERE menu_id = ? AND repas_id = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, portions);
            ps.setInt(2, menuId);
            ps.setInt(3, repasId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to update meal portions", e);
        }
    }

    public void removeLine(int menuId, int repasId) {
        String sql = "DELETE FROM menu_lines WHERE menu_id = ? AND repas_id = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, menuId);
            ps.setInt(2, repasId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to remove meal from menu", e);
        }
    }

    public void clearMenu(int menuId) {
        String sql = "DELETE FROM menu_lines WHERE menu_id = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, menuId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to clear menu", e);
        }
    }

    public int countAllMenus() {
        String sql = "SELECT COUNT(DISTINCT menu_id) FROM menu_lines";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DaoException("Failed to count menus", e);
        }
    }

    private ArrayList<LigneMenu> findLinesByMenuId(Connection conn, int menuId) throws SQLException {
        String sql = "SELECT ml.id AS line_id, ml.menu_id, ml.portions, " +
                     "r.id AS repas_id, r.nom, r.category_id, c.name AS category_name, " +
                     "r.glucides, r.proteines, r.lipides, r.image_url, r.description, r.active " +
                     "FROM menu_lines ml " +
                     "JOIN repas r ON ml.repas_id = r.id " +
                     "JOIN categories c ON r.category_id = c.id " +
                     "WHERE ml.menu_id = ? " +
                     "ORDER BY ml.id ASC";
        ArrayList<LigneMenu> lines = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, menuId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Repas r = new Repas();
                    r.setId(rs.getInt("repas_id"));
                    r.setNom(rs.getString("nom"));
                    r.setCategoryId(rs.getInt("category_id"));
                    r.setCategorie(rs.getString("category_name"));
                    r.setGlucides(rs.getDouble("glucides"));
                    r.setProteines(rs.getDouble("proteines"));
                    r.setLipides(rs.getDouble("lipides"));
                    r.setImageUrl(rs.getString("image_url"));
                    r.setDescription(rs.getString("description"));
                    r.setActive(rs.getBoolean("active"));

                    LigneMenu line = new LigneMenu(r, rs.getInt("portions"));
                    line.setId(rs.getInt("line_id"));
                    line.setMenuId(rs.getInt("menu_id"));
                    lines.add(line);
                }
            }
        }
        return lines;
    }
}
