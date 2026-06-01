package com.securitesociale.dao;

import com.securitesociale.config.DatabaseManager;
import com.securitesociale.model.FeuilleMaladie;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FeuilleMaladieDAO {

    private static final Logger log = LoggerFactory.getLogger(FeuilleMaladieDAO.class);

    public int creer(int numConsultation) {
        String sql = "INSERT INTO feuilles_maladie (date_emission, statut, num_consultation) VALUES (CURRENT_DATE, 'EN_ATTENTE', ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, numConsultation);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            log.error("Erreur création feuille maladie : {}", e.getMessage());
        }
        return -1;
    }

    public List<FeuilleMaladie> listerEnAttente() {
        return listerParStatut("EN_ATTENTE");
    }

    public List<FeuilleMaladie> listerParStatut(String statut) {
        String sql = """
            SELECT f.*, c.date_consult, c.diagnostic,
                   CONCAT(a.prenom,' ',a.nom) AS nom_assure,
                   CONCAT(m.prenom,' ',m.nom) AS nom_medecin
            FROM feuilles_maladie f
            JOIN consultations c ON f.num_consultation = c.num_consultation
            JOIN assures a ON c.num_assure = a.num_assure
            JOIN medecins m ON c.num_medecin = m.num_medecin
            WHERE f.statut = ?
            ORDER BY f.date_emission DESC
            """;
        List<FeuilleMaladie> liste = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapper(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur liste feuilles statut {} : {}", statut, e.getMessage());
        }
        return liste;
    }

    public List<FeuilleMaladie> listerTous() {
        String sql = """
            SELECT f.*, c.date_consult, c.diagnostic,
                   CONCAT(a.prenom,' ',a.nom) AS nom_assure,
                   CONCAT(m.prenom,' ',m.nom) AS nom_medecin
            FROM feuilles_maladie f
            JOIN consultations c ON f.num_consultation = c.num_consultation
            JOIN assures a ON c.num_assure = a.num_assure
            JOIN medecins m ON c.num_medecin = m.num_medecin
            ORDER BY f.date_emission DESC
            """;
        List<FeuilleMaladie> liste = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapper(rs));
        } catch (SQLException e) {
            log.error("Erreur liste toutes feuilles : {}", e.getMessage());
        }
        return liste;
    }

    public List<FeuilleMaladie> listerParMedecin(int numMedecin) {
        String sql = """
            SELECT f.*, c.date_consult, c.diagnostic,
                   CONCAT(a.prenom,' ',a.nom) AS nom_assure,
                   CONCAT(m.prenom,' ',m.nom) AS nom_medecin
            FROM feuilles_maladie f
            JOIN consultations c ON f.num_consultation = c.num_consultation
            JOIN assures a ON c.num_assure = a.num_assure
            JOIN medecins m ON c.num_medecin = m.num_medecin
            WHERE c.num_medecin = ?
            ORDER BY f.date_emission DESC
            """;
        List<FeuilleMaladie> liste = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numMedecin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapper(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur feuilles médecin #{} : {}", numMedecin, e.getMessage());
        }
        return liste;
    }

    public Optional<FeuilleMaladie> trouverParId(int numFeuille) {
        String sql = """
            SELECT f.*, c.date_consult, c.diagnostic,
                   CONCAT(a.prenom,' ',a.nom) AS nom_assure,
                   CONCAT(m.prenom,' ',m.nom) AS nom_medecin
            FROM feuilles_maladie f
            JOIN consultations c ON f.num_consultation = c.num_consultation
            JOIN assures a ON c.num_assure = a.num_assure
            JOIN medecins m ON c.num_medecin = m.num_medecin
            WHERE f.num_feuille = ?
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numFeuille);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapper(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur recherche feuille #{} : {}", numFeuille, e.getMessage());
        }
        return Optional.empty();
    }

    public boolean changerStatut(int numFeuille, String statut) {
        String sql = "UPDATE feuilles_maladie SET statut = ? WHERE num_feuille = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, numFeuille);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Erreur changement statut feuille #{} : {}", numFeuille, e.getMessage());
        }
        return false;
    }

    public int compterEnAttente() {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) FROM feuilles_maladie WHERE statut = 'EN_ATTENTE'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            log.error("Erreur comptage feuilles en attente : {}", e.getMessage());
        }
        return 0;
    }

    private FeuilleMaladie mapper(ResultSet rs) throws SQLException {
        FeuilleMaladie f = new FeuilleMaladie();
        f.setNumFeuille(rs.getInt("num_feuille"));
        Date de = rs.getDate("date_emission");
        if (de != null) f.setDateEmission(de.toLocalDate());
        f.setStatut(rs.getString("statut"));
        f.setNumConsultation(rs.getInt("num_consultation"));
        f.setNomAssure(rs.getString("nom_assure"));
        f.setNomMedecin(rs.getString("nom_medecin"));
        Date dc = rs.getDate("date_consult");
        if (dc != null) f.setDateConsult(dc.toLocalDate());
        f.setDiagnostic(rs.getString("diagnostic"));
        return f;
    }
}
