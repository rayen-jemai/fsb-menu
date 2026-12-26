package tn.fsb.nutri.dao;

import tn.fsb.nutri.model.NutritionGoal;
import tn.fsb.nutri.util.DatabasePool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * JDBC repository for {@link NutritionGoal} persistence.
 */
public class NutritionGoalDao {

    public NutritionGoal findByUserId(int userId) {
        String sql = "SELECT id, user_id, target_calories, target_proteines, target_glucides, target_lipides, updated_at " +
                     "FROM nutrition_goals WHERE user_id = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    NutritionGoal g = new NutritionGoal();
                    g.setId(rs.getInt("id"));
                    g.setUserId(rs.getInt("user_id"));
                    g.setTargetCalories(rs.getDouble("target_calories"));
                    g.setTargetProteines(rs.getDouble("target_proteines"));
                    g.setTargetGlucides(rs.getDouble("target_glucides"));
                    g.setTargetLipides(rs.getDouble("target_lipides"));
                    g.setUpdatedAt(rs.getTimestamp("updated_at"));
                    return g;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to fetch nutrition goal", e);
        }
    }

    public NutritionGoal upsert(NutritionGoal goal) {
        NutritionGoal existing = findByUserId(goal.getUserId());
        if (existing == null) {
            String insertSql = "INSERT INTO nutrition_goals (user_id, target_calories, target_proteines, target_glucides, target_lipides) " +
                               "VALUES (?, ?, ?, ?, ?)";
            try (Connection conn = DatabasePool.getConnection();
                 PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, goal.getUserId());
                ps.setDouble(2, goal.getTargetCalories());
                ps.setDouble(3, goal.getTargetProteines());
                ps.setDouble(4, goal.getTargetGlucides());
                ps.setDouble(5, goal.getTargetLipides());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        goal.setId(keys.getInt(1));
                    }
                }
                return goal;
            } catch (SQLException e) {
                throw new DaoException("Failed to insert nutrition goal", e);
            }
        } else {
            String updateSql = "UPDATE nutrition_goals SET target_calories = ?, target_proteines = ?, " +
                               "target_glucides = ?, target_lipides = ?, updated_at = CURRENT_TIMESTAMP WHERE user_id = ?";
            try (Connection conn = DatabasePool.getConnection();
                 PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setDouble(1, goal.getTargetCalories());
                ps.setDouble(2, goal.getTargetProteines());
                ps.setDouble(3, goal.getTargetGlucides());
                ps.setDouble(4, goal.getTargetLipides());
                ps.setInt(5, goal.getUserId());
                ps.executeUpdate();
                goal.setId(existing.getId());
                return goal;
            } catch (SQLException e) {
                throw new DaoException("Failed to update nutrition goal", e);
            }
        }
    }
}
