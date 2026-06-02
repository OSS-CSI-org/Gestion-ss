package com.securitesociale;

import com.securitesociale.config.DatabaseManager;
import com.securitesociale.service.DemoDataService;
import com.securitesociale.util.NavigationUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Point d'entrée de l'application Gestion OSS.
 *
 * Séquence de démarrage :
 *   1. Initialise le pool HikariCP
 *   2. Exécute le script SQL (crée tables + insère données de démo)
 *   3. Génère les vrais hashs BCrypt pour les comptes de démo
 *   4. Ouvre l'écran de connexion
 */
public class App extends Application {

    private static final Logger log = LoggerFactory.getLogger(App.class);

    @Override
    public void start(Stage primaryStage) throws Exception {
        NavigationUtil.setMainStage(primaryStage);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setTitle("Gestion OSS — Connexion");
        primaryStage.setResizable(false);
        primaryStage.show();
        log.info("Application Gestion OSS v2.0 démarrée.");
    }

    @Override
    public void init() {
        log.info("Initialisation de la base de données...");
        // 1. Connexion + création du schéma + insertion données de démo (init.sql)
        DatabaseManager.initialize();
        // 2. Générer les vrais hashs BCrypt pour les comptes de démo
        new DemoDataService().initialiserDonneesDemo();
        log.info("Initialisation terminée. Application prête.");
    }

    @Override
    public void stop() {
        DatabaseManager.shutdown();
        log.info("Application arrêtée proprement.");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
