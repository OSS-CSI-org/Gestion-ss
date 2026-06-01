package com.securitesociale.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Utilitaire de navigation entre les vues JavaFX.
 */
public class NavigationUtil {

    private static final Logger log = LoggerFactory.getLogger(NavigationUtil.class);
    private static Stage mainStage;

    private NavigationUtil() {}

    public static void setMainStage(Stage stage) {
        mainStage = stage;
    }

    public static Stage getMainStage() {
        return mainStage;
    }

    /**
     * Navigue vers une vue FXML et retourne le contrôleur chargé.
     */
    public static <T> T naviguerVers(String fxmlPath, String titre) {
        try {
            FXMLLoader loader = new FXMLLoader(NavigationUtil.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(NavigationUtil.class.getResource("/css/style.css").toExternalForm());
            mainStage.setScene(scene);
            mainStage.setTitle("Gestion OSS — " + titre);
            mainStage.show();
            return loader.getController();
        } catch (IOException | NullPointerException e) {
            log.error("Impossible de charger la vue : {} — {}", fxmlPath, e.getMessage());
            AlertUtil.erreur("Erreur de navigation", "Impossible de charger : " + fxmlPath);
            return null;
        }
    }

    /**
     * Charge un FXML dans un AnchorPane ou conteneur existant.
     * Retourne le loader pour accéder au contrôleur.
     */
    public static FXMLLoader chargerFXML(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(NavigationUtil.class.getResource(fxmlPath));
            loader.load();
            return loader;
        } catch (IOException e) {
            log.error("Erreur chargement FXML : {} — {}", fxmlPath, e.getMessage());
            return null;
        }
    }
}
