package com.securitesociale.dao;

import com.securitesociale.config.DatabaseManager;
import com.securitesociale.model.LogEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LogDAO {

    private static final Logger log = LoggerFactory.getLogger(LogDAO.class);

    public void enregistrer(String utilisateur, String action, String details) {
        String sql = "INSERT INTO logs (utilisateur, action, details) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, utilisateur);
            ps.setString(2, action);
            ps.setString(3, details);
            ps.executeUpdate();
        } catch (SQLException e) {
            log.error("Erreur enregistrement log : {}", e.getMessage());
        }
    }

    public List<LogEntry> listerTous(int limite) {
        String sql = "SELECT * FROM logs ORDER BY created_at DESC LIMIT ?";
        List<LogEntry> liste = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("created_at");
                    liste.add(new LogEntry(
                            rs.getInt("id"),
                            rs.getString("utilisateur"),
                            rs.getString("action"),
                            rs.getString("details"),
                            ts != null ? ts.toLocalDateTime() : LocalDateTime.now()
                    ));
                }
            }
        } catch (SQLException e) {
            log.error("Erreur lecture logs : {}", e.getMessage());
        }
        return liste;
    }

    public List<LogEntry> rechercher(String terme) {
        String sql = """
            SELECT * FROM logs
            WHERE LOWER(utilisateur) LIKE ? OR LOWER(action) LIKE ? OR LOWER(details) LIKE ?
            ORDER BY created_at DESC LIMIT 500
            """;
        List<LogEntry> liste = new ArrayList<>();
        String p = "%" + terme.toLowerCase() + "%";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p); ps.setString(2, p); ps.setString(3, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("created_at");
                    liste.add(new LogEntry(
                            rs.getInt("id"),
                            rs.getString("utilisateur"),
                            rs.getString("action"),
                            rs.getString("details"),
                            ts != null ? ts.toLocalDateTime() : LocalDateTime.now()
                    ));
                }
            }
        } catch (SQLException e) {
            log.error("Erreur recherche logs : {}", e.getMessage());
        }
        return liste;
    }
}
