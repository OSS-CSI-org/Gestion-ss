package com.securitesociale.service;

import com.securitesociale.config.DatabaseManager;
import com.securitesociale.dao.LogDAO;
import com.securitesociale.dao.MedecinDAO;
import com.securitesociale.model.Medecin;
import com.securitesociale.util.PasswordUtil;
import com.securitesociale.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.Optional;

/**
 * Service d'authentification — Agent SS et Médecins.
 */
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final MedecinDAO medecinDAO = new MedecinDAO();
    private final LogDAO logDAO = new LogDAO();

    /**
     * Authentifie un Agent de Sécurité Sociale.
     * @return true si l'authentification réussit
     */
    public boolean authentifierAgentSS(String login, String motDePasse) {
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            return false;
        }

        String sql = "SELECT mot_de_passe FROM agents_ss WHERE login = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hash = rs.getString("mot_de_passe");
                    if (PasswordUtil.verify(motDePasse, hash)) {
                        SessionManager.getInstance().ouvrirSessionAgentSS(login.trim());
                        logDAO.enregistrer(login, "LOGIN_SUCCESS", "Connexion Agent SS réussie");
                        log.info("Agent SS connecté : {}", login);
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            log.error("Erreur authentification Agent SS : {}", e.getMessage());
        }
        logDAO.enregistrer(login, "LOGIN_FAILED", "Tentative de connexion Agent SS échouée");
        return false;
    }

    /**
     * Authentifie un Médecin.
     * @return Optional<Medecin> si l'authentification réussit
     */
    public Optional<Medecin> authentifierMedecin(String login, String motDePasse) {
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            return Optional.empty();
        }

        Optional<Medecin> medecinOpt = medecinDAO.trouverParLogin(login.trim());
        if (medecinOpt.isPresent()) {
            Medecin medecin = medecinOpt.get();
            if (PasswordUtil.verify(motDePasse, medecin.getMotDePasse())) {
                SessionManager.getInstance().ouvrirSessionMedecin(medecin);
                logDAO.enregistrer(login, "LOGIN_SUCCESS",
                        "Connexion Médecin réussie — " + medecin.getTypeMedecin());
                log.info("Médecin connecté : {} ({})", login, medecin.getTypeMedecin());
                return Optional.of(medecin);
            }
        }
        logDAO.enregistrer(login, "LOGIN_FAILED", "Tentative de connexion Médecin échouée");
        return Optional.empty();
    }

    /**
     * Déconnexion — ferme la session courante.
     */
    public void deconnecter() {
        SessionManager session = SessionManager.getInstance();
        if (session.estConnecte()) {
            logDAO.enregistrer(session.getLoginUtilisateur(), "LOGOUT",
                    "Déconnexion — rôle : " + session.getRole());
            session.fermerSession();
        }
    }

    /**
     * Initialise le compte Agent SS par défaut au premier démarrage.
     * Login: admin / Password: Admin@2026
     */
    public void initialiserCompteAdminParDefaut() {
        String sql = "SELECT COUNT(*) FROM agents_ss";
        try (Connection conn = DatabaseManager.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertSql = "INSERT INTO agents_ss (login, mot_de_passe) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, "admin");
                    ps.setString(2, PasswordUtil.hash("Admin@2026"));
                    ps.executeUpdate();
                    log.info("Compte admin par défaut créé : admin / Admin@2026");
                }
            }
        } catch (SQLException e) {
            log.error("Erreur initialisation compte admin : {}", e.getMessage());
        }
    }
}
