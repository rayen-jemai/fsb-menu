package tn.fsb.nutri.dao;

import tn.fsb.nutri.model.DailyLog;
import tn.fsb.nutri.util.DatabasePool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC repository for {@link DailyLog} snapshots.
 */
public class DailyLogDao {

    public List<DailyLog> findRecentByUserId(int userId, int limit) {
        String sql = "SELECT id, user_id, log_date, total_calories, total_glucides, total_proteines, total_lipides, notes, created_at " +
                     "FROM daily_logs WHERE user_id = ? ORDER BY log_date DESC LIMIT ?";
        List<DailyLog> logs = new ArrayList<>();
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DailyLog log = new DailyLog();
                    log.setId(rs.getInt("id"));
                    log.setUserId(rs.getInt("user_id"));
                    log.setLogDate(rs.getDate("log_date"));
                    log.setTotalCalories(rs.getDouble("total_calories"));
                    log.setTotalGlucides(rs.getDouble("total_glucides"));
                    log.setTotalProteines(rs.getDouble("total_proteines"));
                    log.setTotalLipides(rs.getDouble("total_lipides"));
                    log.setNotes(rs.getString("notes"));
                    log.setCreatedAt(rs.getTimestamp("created_at"));
                    logs.add(log);
                }
            }
            return logs;
        } catch (SQLException e) {
            throw new DaoException("Failed to fetch daily logs", e);
        }
    }

    public void upsert(DailyLog log) {
        String checkSql = "SELECT id FROM daily_logs WHERE user_id = ? AND log_date = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement check = conn.prepareStatement(checkSql)) {
            check.setInt(1, log.getUserId());
            check.setDate(2, log.getLogDate());
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    String upd = "UPDATE daily_logs SET total_calories = ?, total_glucides = ?, total_proteines = ?, " +
                                 "total_lipides = ?, notes = ? WHERE id = ?";
                    try (PreparedStatement ps = conn.prepareStatement(upd)) {
                        ps.setDouble(1, log.getTotalCalories());
                        ps.setDouble(2, log.getTotalGlucides());
                        ps.setDouble(3, log.getTotalProteines());
                        ps.setDouble(4, log.getTotalLipides());
                        ps.setString(5, log.getNotes());
                        ps.setInt(6, rs.getInt("id"));
                        ps.executeUpdate();
                    }
                } else {
                    String ins = "INSERT INTO daily_logs (user_id, log_date, total_calories, total_glucides, total_proteines, total_lipides, notes) " +
                                 "VALUES (?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(ins)) {
                        ps.setInt(1, log.getUserId());
                        ps.setDate(2, log.getLogDate());
                        ps.setDouble(3, log.getTotalCalories());
                        ps.setDouble(4, log.getTotalGlucides());
                        ps.setDouble(5, log.getTotalProteines());
                        ps.setDouble(6, log.getTotalLipides());
                        ps.setString(7, log.getNotes());
                        ps.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to upsert daily log", e);
        }
    }
}
