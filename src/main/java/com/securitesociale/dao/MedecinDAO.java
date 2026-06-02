package com.securitesociale.dao;

import com.securitesociale.config.DatabaseManager;
import com.securitesociale.model.Medecin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO pour la gestion des médecins (généralistes et spécialistes).
 */
public class MedecinDAO {

    private static final Logger log = LoggerFactory.getLogger(MedecinDAO.class);

    // ── Créer ──────────────────────────────────────────────────────
    public boolean creer(Medecin m) {
        String sql = """
            INSERT INTO medecins (nom, prenom, email, date_naissance, sexe, login,
                                  mot_de_passe, type_medecin, type_formation, nom_specialite, actif)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getPrenom());
            ps.setString(3, m.getEmail());
            ps.setDate(4, m.getDateNaissance() != null ? Date.valueOf(m.getDateNaissance()) : null);
            ps.setString(5, m.getSexe());
            ps.setString(6, m.getLogin());
            ps.setString(7, m.getMotDePasse());
            ps.setString(8, m.getTypeMedecin());
            ps.setString(9, m.getTypeFormation());
            ps.setString(10, m.getNomSpecialite());
            ps.setBoolean(11, m.isActif());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) m.setNumMedecin(keys.getInt(1));
                }
                log.info("Médecin créé : {} {}", m.getNom(), m.getPrenom());
                return true;
            }
        } catch (SQLException e) {
            log.error("Erreur création médecin : {}", e.getMessage());
        }
        return false;
    }

    // ── Authentification ──────────────────────────────────────────
    public Optional<Medecin> trouverParLogin(String login) {
        String sql = "SELECT * FROM medecins WHERE LOWER(login) = LOWER(?) AND actif = TRUE";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapper(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur recherche médecin login {} : {}", login, e.getMessage());
        }
        return Optional.empty();
    }

    // ── Lire par ID ────────────────────────────────────────────────
    public Optional<Medecin> trouverParId(int numMedecin) {
        String sql = "SELECT * FROM medecins WHERE num_medecin = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numMedecin);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapper(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur recherche médecin #{} : {}", numMedecin, e.getMessage());
        }
        return Optional.empty();
    }

    // ── Lister tous ────────────────────────────────────────────────
    public List<Medecin> listerTous() {
        return rechercher("");
    }

    // ── Lister spécialistes ────────────────────────────────────────
    public List<Medecin> listerSpecialistes() {
        String sql = "SELECT * FROM medecins WHERE type_medecin = 'SPECIALISTE' AND actif = TRUE ORDER BY nom";
        List<Medecin> liste = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(mapper(rs));
        } catch (SQLException e) {
            log.error("Erreur liste spécialistes : {}", e.getMessage());
        }
        return liste;
    }

    // ── Recherche ──────────────────────────────────────────────────
    public List<Medecin> rechercher(String terme) {
        String sql = """
            SELECT * FROM medecins
            WHERE (LOWER(nom) LIKE ? OR LOWER(prenom) LIKE ? OR LOWER(login) LIKE ?)
            ORDER BY nom, prenom
            """;
        List<Medecin> liste = new ArrayList<>();
        String p = "%" + (terme == null ? "" : terme.toLowerCase()) + "%";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p); ps.setString(2, p); ps.setString(3, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapper(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur recherche médecins : {}", e.getMessage());
        }
        return liste;
    }

    // ── Mettre à jour ─────────────────────────────────────────────
    public boolean mettreAJour(Medecin m) {
        String sql = """
            UPDATE medecins SET nom=?, prenom=?, email=?, date_naissance=?, sexe=?,
                type_medecin=?, type_formation=?, nom_specialite=?, actif=?
            WHERE num_medecin=?
            """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getPrenom());
            ps.setString(3, m.getEmail());
            ps.setDate(4, m.getDateNaissance() != null ? Date.valueOf(m.getDateNaissance()) : null);
            ps.setString(5, m.getSexe());
            ps.setString(6, m.getTypeMedecin());
            ps.setString(7, m.getTypeFormation());
            ps.setString(8, m.getNomSpecialite());
            ps.setBoolean(9, m.isActif());
            ps.setInt(10, m.getNumMedecin());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Erreur mise à jour médecin : {}", e.getMessage());
        }
        return false;
    }

    // ── Changer mot de passe ───────────────────────────────────────
    public boolean changerMotDePasse(int numMedecin, String hashNouveauMdp) {
        String sql = "UPDATE medecins SET mot_de_passe = ? WHERE num_medecin = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashNouveauMdp);
            ps.setInt(2, numMedecin);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Erreur changement mot de passe : {}", e.getMessage());
        }
        return false;
    }

    // ── Désactiver (soft delete) ───────────────────────────────────
    public boolean desactiver(int numMedecin) {
        String sql = "UPDATE medecins SET actif = FALSE WHERE num_medecin = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numMedecin);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Erreur désactivation médecin #{} : {}", numMedecin, e.getMessage());
        }
        return false;
    }

    // ── Compter ────────────────────────────────────────────────────
    public int compter() {
        try (Connection conn = DatabaseManager.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM medecins WHERE actif = TRUE")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            log.error("Erreur comptage médecins : {}", e.getMessage());
        }
        return 0;
    }

    // ── Mapper ─────────────────────────────────────────────────────
    private Medecin mapper(ResultSet rs) throws SQLException {
        Medecin m = new Medecin();
        m.setNumMedecin(rs.getInt("num_medecin"));
        m.setNom(rs.getString("nom"));
        m.setPrenom(rs.getString("prenom"));
        m.setEmail(rs.getString("email"));
        Date d = rs.getDate("date_naissance");
        if (d != null) m.setDateNaissance(d.toLocalDate());
        m.setSexe(rs.getString("sexe"));
        m.setLogin(rs.getString("login"));
        m.setMotDePasse(rs.getString("mot_de_passe"));
        m.setTypeMedecin(rs.getString("type_medecin"));
        m.setTypeFormation(rs.getString("type_formation"));
        m.setNomSpecialite(rs.getString("nom_specialite"));
        m.setActif(rs.getBoolean("actif"));
        return m;
    }
}
