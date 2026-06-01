package com.securitesociale.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Gestionnaire centralisé de la connexion PostgreSQL via HikariCP.
 * Initialise automatiquement le schéma au premier démarrage.
 */
public class DatabaseManager {

    private static final Logger log = LoggerFactory.getLogger(DatabaseManager.class);
    private static HikariDataSource dataSource;

    private DatabaseManager() {}

    /**
     * Initialise le pool de connexions. Appelé une seule fois au démarrage.
     */
    public static synchronized void initialize() {
        if (dataSource != null && !dataSource.isClosed()) return;

        Properties props = loadProperties();
        HikariConfig config = new HikariConfig();

        config.setJdbcUrl(props.getProperty("db.url", "jdbc:postgresql://localhost:5432/securite_sociale"));
        config.setUsername(props.getProperty("db.username","postgres"));
        config.setPassword(props.getProperty("db.password","postgres"));
        config.setDriverClassName("org.postgresql.Driver");

        config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.maximumPoolSize", "10")));
        config.setMinimumIdle(Integer.parseInt(props.getProperty("db.pool.minimumIdle", "2")));
        config.setConnectionTimeout(Long.parseLong(props.getProperty("db.pool.connectionTimeout", "30000")));
        config.setIdleTimeout(Long.parseLong(props.getProperty("db.pool.idleTimeout", "600000")));
        config.setMaxLifetime(Long.parseLong(props.getProperty("db.pool.maxLifetime", "1800000")));
        config.setPoolName("OSSPool");

        // Validation query
        config.setConnectionTestQuery("SELECT 1");

        dataSource = new HikariDataSource(config);
        log.info("Pool HikariCP initialisé — {}", config.getJdbcUrl());

        initializeSchema();
    }

    /**
     * Obtient une connexion depuis le pool.
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new SQLException("Le pool de connexions n'est pas initialisé. Appelez DatabaseManager.initialize() d'abord.");
        }
        return dataSource.getConnection();
    }

    /**
     * Ferme proprement le pool.
     */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            log.info("Pool HikariCP fermé.");
        }
    }

    /**
     * Exécute le script SQL d'initialisation du schéma.
     */
    private static void initializeSchema() {
        String sql = loadSqlScript("/db/init.sql");
        if (sql == null || sql.isBlank()) {
            log.warn("Script SQL d'initialisation introuvable ou vide.");
            return;
        }
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            // Exécuter le script complet
            stmt.execute(sql);
            log.info("Schéma initialisé avec succès.");
        } catch (SQLException e) {
            // En cas de tables déjà existantes, c'est normal (IF NOT EXISTS)
            log.info("Initialisation du schéma : {}", e.getMessage());
        }
    }

    private static String loadSqlScript(String resourcePath) {
        try (InputStream is = DatabaseManager.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                log.error("Ressource SQL introuvable : {}", resourcePath);
                return null;
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("Erreur lecture script SQL : {}", e.getMessage());
            return null;
        }
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = DatabaseManager.class.getResourceAsStream("/application.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            log.warn("Fichier application.properties non trouvé, utilisation des valeurs par défaut.");
        }
        return props;
    }
}
