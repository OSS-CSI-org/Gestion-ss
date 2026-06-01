package com.securitesociale.dao;

import com.securitesociale.config.DatabaseManager;
import com.securitesociale.model.Assure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO pour la gestion des assurés.
 * Toutes les requêtes utilisent PreparedStatement — aucune concaténation SQL.
 */
public class AssureDAO {

    private static final Logger log = LoggerFactory.getLogger(AssureDAO.class);

    // ── Créer ──────────────────────────────────────────────────────
    public boolean creer(Assure a) {
        String sql = """
            INSERT INTO assures (nom, prenom, email, date_naissance, sexe,
                                 num_compte_bancaire, num_medecin_traitant)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getNom());
            ps.setString(2, a.getPrenom());
            ps.setString(3, a.getEmail());
            ps.setDate(4, a.getDateNaissance() != null ? Date.valueOf(a.getDateNaissance()) : null);
            ps.setString(5, a.getSexe());
            ps.setString(6, a.getNumCompteBancaire());
            if (a.getNumMedecinTraitant() > 0)
                ps.setInt(7, a.getNumMedecinTraitant());
            else
                ps.setNull(7, Types.INTEGER);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) a.setNumAssure(keys.getInt(1));
                }
                log.info("Assuré créé : {} {}", a.getNom(), a.getPrenom());
                return true;
            }
        } catch (SQLException e) {
            log.error("Erreur création assuré : {}", e.getMessage());
        }
        return false;
    }

    // ── Lire par ID ────────────────────────────────────────────────
    public Optional<Assure> trouverParId(int numAssure) {
        String sql = """
            SELECT a.*, CONCAT(m.prenom, ' ', m.nom) AS nom_medecin
            FROM assures a
            LEFT JOIN medecins m ON a.num_medecin_traitant = m.num_medecin
            WHERE a.num_assure = ?
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numAssure);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapper(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur recherche assuré #{} : {}", numAssure, e.getMessage());
        }
        return Optional.empty();
    }

    // ── Lister tous ────────────────────────────────────────────────
    public List<Assure> listerTous() {
        return rechercher("");
    }

    // ── Recherche par nom/prénom ───────────────────────────────────
    public List<Assure> rechercher(String terme) {
        String sql = """
            SELECT a.*, CONCAT(m.prenom, ' ', m.nom) AS nom_medecin
            FROM assures a
            LEFT JOIN medecins m ON a.num_medecin_traitant = m.num_medecin
            WHERE LOWER(a.nom) LIKE ? OR LOWER(a.prenom) LIKE ?
            ORDER BY a.nom, a.prenom
            """;
        List<Assure> liste = new ArrayList<>();
        String pattern = "%" + (terme == null ? "" : terme.toLowerCase()) + "%";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapper(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur recherche assurés : {}", e.getMessage());
        }
        return liste;
    }

    // ── Mettre à jour ─────────────────────────────────────────────
    public boolean mettreAJour(Assure a) {
        String sql = """
            UPDATE assures SET nom=?, prenom=?, email=?, date_naissance=?,
                sexe=?, num_compte_bancaire=?, num_medecin_traitant=?
            WHERE num_assure=?
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getNom());
            ps.setString(2, a.getPrenom());
            ps.setString(3, a.getEmail());
            ps.setDate(4, a.getDateNaissance() != null ? Date.valueOf(a.getDateNaissance()) : null);
            ps.setString(5, a.getSexe());
            ps.setString(6, a.getNumCompteBancaire());
            if (a.getNumMedecinTraitant() > 0)
                ps.setInt(7, a.getNumMedecinTraitant());
            else
                ps.setNull(7, Types.INTEGER);
            ps.setInt(8, a.getNumAssure());
            boolean ok = ps.executeUpdate() > 0;
            if (ok) log.info("Assuré #{} mis à jour.", a.getNumAssure());
            return ok;
        } catch (SQLException e) {
            log.error("Erreur mise à jour assuré : {}", e.getMessage());
        }
        return false;
    }

    // ── Supprimer (soft delete non applicable ici — vrai delete) ──
    public boolean supprimer(int numAssure) {
        String sql = "DELETE FROM assures WHERE num_assure = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numAssure);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) log.info("Assuré #{} supprimé.", numAssure);
            return ok;
        } catch (SQLException e) {
            log.error("Erreur suppression assuré #{} : {}", numAssure, e.getMessage());
        }
        return false;
    }

    // ── Compter ────────────────────────────────────────────────────
    public int compter() {
        try (Connection conn = DatabaseManager.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM assures")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            log.error("Erreur comptage assurés : {}", e.getMessage());
        }
        return 0;
    }

    // ── Mapper ResultSet → Assure ──────────────────────────────────
    private Assure mapper(ResultSet rs) throws SQLException {
        Assure a = new Assure();
        a.setNumAssure(rs.getInt("num_assure"));
        a.setNom(rs.getString("nom"));
        a.setPrenom(rs.getString("prenom"));
        a.setEmail(rs.getString("email"));
        Date d = rs.getDate("date_naissance");
        if (d != null) a.setDateNaissance(d.toLocalDate());
        a.setSexe(rs.getString("sexe"));
        a.setNumCompteBancaire(rs.getString("num_compte_bancaire"));
        a.setNumMedecinTraitant(rs.getInt("num_medecin_traitant"));
        a.setNomMedecinTraitant(rs.getString("nom_medecin"));
        return a;
    }
}
