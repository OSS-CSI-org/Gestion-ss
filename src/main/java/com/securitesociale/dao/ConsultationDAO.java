package com.securitesociale.dao;

import com.securitesociale.config.DatabaseManager;
import com.securitesociale.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// ════════════════════════════════════════════════════════════════
//  ConsultationDAO
// ════════════════════════════════════════════════════════════════
public class ConsultationDAO {

    private static final Logger log = LoggerFactory.getLogger(ConsultationDAO.class);

    public int creer(Consultation c) {
        String sql = """
            INSERT INTO consultations (date_consult, motif, diagnostic, num_medecin, num_assure)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, Date.valueOf(c.getDateConsult() != null ? c.getDateConsult() : java.time.LocalDate.now()));
            ps.setString(2, c.getMotif());
            ps.setString(3, c.getDiagnostic());
            ps.setInt(4, c.getNumMedecin());
            ps.setInt(5, c.getNumAssure());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    c.setNumConsultation(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            log.error("Erreur création consultation : {}", e.getMessage());
        }
        return -1;
    }

    public List<Consultation> listerParMedecin(int numMedecin) {
        String sql = """
            SELECT c.*, CONCAT(m.prenom,' ',m.nom) AS nom_medecin,
                   CONCAT(a.prenom,' ',a.nom) AS nom_assure
            FROM consultations c
            JOIN medecins m ON c.num_medecin = m.num_medecin
            JOIN assures a ON c.num_assure = a.num_assure
            WHERE c.num_medecin = ? ORDER BY c.date_consult DESC
            """;
        List<Consultation> liste = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numMedecin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapperConsultation(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur consultations médecin #{} : {}", numMedecin, e.getMessage());
        }
        return liste;
    }

    public List<Consultation> listerTous() {
        String sql = """
            SELECT c.*, CONCAT(m.prenom,' ',m.nom) AS nom_medecin,
                   CONCAT(a.prenom,' ',a.nom) AS nom_assure
            FROM consultations c
            JOIN medecins m ON c.num_medecin = m.num_medecin
            JOIN assures a ON c.num_assure = a.num_assure
            ORDER BY c.date_consult DESC
            """;
        List<Consultation> liste = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapperConsultation(rs));
        } catch (SQLException e) {
            log.error("Erreur liste consultations : {}", e.getMessage());
        }
        return liste;
    }

    public int compterAujourdhui() {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) FROM consultations WHERE date_consult = CURRENT_DATE")) {
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            log.error("Erreur comptage consultations : {}", e.getMessage());
        }
        return 0;
    }

    private Consultation mapperConsultation(ResultSet rs) throws SQLException {
        Consultation c = new Consultation();
        c.setNumConsultation(rs.getInt("num_consultation"));
        Date d = rs.getDate("date_consult");
        if (d != null) c.setDateConsult(d.toLocalDate());
        c.setMotif(rs.getString("motif"));
        c.setDiagnostic(rs.getString("diagnostic"));
        c.setNumMedecin(rs.getInt("num_medecin"));
        c.setNumAssure(rs.getInt("num_assure"));
        c.setNomMedecin(rs.getString("nom_medecin"));
        c.setNomAssure(rs.getString("nom_assure"));
        return c;
    }
}
