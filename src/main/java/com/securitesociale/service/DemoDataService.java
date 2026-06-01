package com.securitesociale.service;

import com.securitesociale.config.DatabaseManager;
import com.securitesociale.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

/**
 * Service d'initialisation des données de démonstration.
 * Génère les vrais hashs BCrypt pour les comptes de démo.
 * Appelé automatiquement au premier démarrage (App.java).
 */
public class DemoDataService {

    private static final Logger log = LoggerFactory.getLogger(DemoDataService.class);

    private static final String MDP_ADMIN   = "Admin@2026";
    private static final String MDP_MEDECIN = "Medecin@2026";

    /**
     * Initialise ou met à jour les comptes de démo avec de vrais hashs BCrypt.
     */
    public void initialiserDonneesDemo() {
        initialiserAgentSS();
        initialiserMedecinsDemo();
        log.info("Données de démonstration initialisées.");
    }

    private void initialiserAgentSS() {
        String countSql = "SELECT COUNT(*) FROM agents_ss WHERE login = 'admin'";
        String insertSql = "INSERT INTO agents_ss (login, mot_de_passe) VALUES ('admin', ?) ON CONFLICT (login) DO UPDATE SET mot_de_passe = EXCLUDED.mot_de_passe";
        try (Connection conn = DatabaseManager.getConnection()) {
            // Vérifier si le hash est valide (BCrypt commence toujours par $2a$)
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT mot_de_passe FROM agents_ss WHERE login = 'admin'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hash = rs.getString(1);
                    if (hash != null && hash.startsWith("$2a$")) {
                        // Hash valide, pas besoin de régénérer
                        return;
                    }
                }
            }
            // Insérer ou mettre à jour avec un vrai hash
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, PasswordUtil.hash(MDP_ADMIN));
                ps.executeUpdate();
                log.info("Compte agent SS 'admin' initialisé avec hash BCrypt valide.");
            }
        } catch (SQLException e) {
            log.error("Erreur init agent SS : {}", e.getMessage());
        }
    }

    private void initialiserMedecinsDemo() {
        // Vérifier si les médecins ont des hashs valides
        String checkSql = "SELECT num_medecin, mot_de_passe FROM medecins WHERE mot_de_passe NOT LIKE '$2a$%' OR mot_de_passe IS NULL";
        String updateSql = "UPDATE medecins SET mot_de_passe = ? WHERE num_medecin = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql);
             ResultSet rs = checkPs.executeQuery()) {
            String hashMedecin = PasswordUtil.hash(MDP_MEDECIN);
            int count = 0;
            while (rs.next()) {
                int numMedecin = rs.getInt("num_medecin");
                try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                    updatePs.setString(1, hashMedecin);
                    updatePs.setInt(2, numMedecin);
                    updatePs.executeUpdate();
                    count++;
                }
            }
            if (count > 0)
                log.info("{} médecin(s) de démo mis à jour avec hash BCrypt valide.", count);
        } catch (SQLException e) {
            log.error("Erreur init médecins démo : {}", e.getMessage());
        }
    }
}
