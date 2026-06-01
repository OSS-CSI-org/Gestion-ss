package com.securitesociale.dao;

import com.securitesociale.config.DatabaseManager;
import com.securitesociale.model.Prescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionDAO {

    private static final Logger log = LoggerFactory.getLogger(PrescriptionDAO.class);

    public boolean creer(Prescription p) {
        String sql = """
            INSERT INTO prescriptions (date_prescription, type, contenu, num_consultation,
                code_medicament, nom_medicament, posologie,
                type_examen, motif_medical, num_specialiste)
            VALUES (CURRENT_DATE, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getType());
            ps.setString(2, p.getContenu());
            ps.setInt(3, p.getNumConsultation());
            ps.setString(4, p.getCodeMedicament());
            ps.setString(5, p.getNomMedicament());
            ps.setString(6, p.getPosologie());
            ps.setString(7, p.getTypeExamen());
            ps.setString(8, p.getMotifMedical());
            if (p.getNumSpecialiste() > 0)
                ps.setInt(9, p.getNumSpecialiste());
            else
                ps.setNull(9, Types.INTEGER);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) p.setNumPrescription(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            log.error("Erreur création prescription : {}", e.getMessage());
        }
        return false;
    }

    public List<Prescription> listerParConsultation(int numConsultation) {
        String sql = """
            SELECT p.*, CONCAT(m.prenom,' ',m.nom) AS nom_specialiste
            FROM prescriptions p
            LEFT JOIN medecins m ON p.num_specialiste = m.num_medecin
            WHERE p.num_consultation = ?
            ORDER BY p.date_prescription
            """;
        List<Prescription> liste = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numConsultation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapper(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur prescriptions consultation #{} : {}", numConsultation, e.getMessage());
        }
        return liste;
    }

    public boolean supprimer(int numPrescription) {
        String sql = "DELETE FROM prescriptions WHERE num_prescription = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numPrescription);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Erreur suppression prescription #{} : {}", numPrescription, e.getMessage());
        }
        return false;
    }

    private Prescription mapper(ResultSet rs) throws SQLException {
        Prescription p = new Prescription();
        p.setNumPrescription(rs.getInt("num_prescription"));
        Date d = rs.getDate("date_prescription");
        if (d != null) p.setDatePrescription(d.toLocalDate());
        p.setType(rs.getString("type"));
        p.setContenu(rs.getString("contenu"));
        p.setNumConsultation(rs.getInt("num_consultation"));
        p.setCodeMedicament(rs.getString("code_medicament"));
        p.setNomMedicament(rs.getString("nom_medicament"));
        p.setPosologie(rs.getString("posologie"));
        p.setTypeExamen(rs.getString("type_examen"));
        p.setMotifMedical(rs.getString("motif_medical"));
        p.setNumSpecialiste(rs.getInt("num_specialiste"));
        p.setNomSpecialiste(rs.getString("nom_specialiste"));
        return p;
    }
}
