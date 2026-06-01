package com.securitesociale.dao;

import com.securitesociale.config.DatabaseManager;
import com.securitesociale.model.Remboursement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RemboursementDAO {

    private static final Logger log = LoggerFactory.getLogger(RemboursementDAO.class);

    public boolean creer(Remboursement r) {
        String sql = """
            INSERT INTO remboursements (nature, taux, montant, mode_reglement, statut, num_feuille)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getNature());
            ps.setBigDecimal(2, r.getTaux());
            ps.setBigDecimal(3, r.getMontant());
            ps.setString(4, r.getModeReglement());
            ps.setString(5, r.getStatut() != null ? r.getStatut() : "EN_ATTENTE");
            ps.setInt(6, r.getNumFeuille());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) r.setNumRemboursement(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            log.error("Erreur création remboursement : {}", e.getMessage());
        }
        return false;
    }

    public boolean marquerEffectue(int numRemboursement) {
        String sql = "UPDATE remboursements SET statut = 'EFFECTUE' WHERE num_remboursement = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numRemboursement);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Erreur validation remboursement #{} : {}", numRemboursement, e.getMessage());
        }
        return false;
    }

    public List<Remboursement> listerTous() {
        String sql = """
            SELECT r.*, CONCAT(a.prenom,' ',a.nom) AS nom_assure
            FROM remboursements r
            JOIN feuilles_maladie f ON r.num_feuille = f.num_feuille
            JOIN consultations c ON f.num_consultation = c.num_consultation
            JOIN assures a ON c.num_assure = a.num_assure
            ORDER BY r.created_at DESC
            """;
        List<Remboursement> liste = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapper(rs));
        } catch (SQLException e) {
            log.error("Erreur liste remboursements : {}", e.getMessage());
        }
        return liste;
    }

    public BigDecimal totalRembourse() {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COALESCE(SUM(montant),0) FROM remboursements WHERE statut='EFFECTUE'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            log.error("Erreur total remboursé : {}", e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    private Remboursement mapper(ResultSet rs) throws SQLException {
        Remboursement r = new Remboursement();
        r.setNumRemboursement(rs.getInt("num_remboursement"));
        r.setNature(rs.getString("nature"));
        r.setTaux(rs.getBigDecimal("taux"));
        r.setMontant(rs.getBigDecimal("montant"));
        r.setModeReglement(rs.getString("mode_reglement"));
        r.setStatut(rs.getString("statut"));
        r.setNumFeuille(rs.getInt("num_feuille"));
        r.setNomAssure(rs.getString("nom_assure"));
        return r;
    }
}
