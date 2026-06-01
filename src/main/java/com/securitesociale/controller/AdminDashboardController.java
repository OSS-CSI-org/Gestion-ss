package com.securitesociale.controller;

import com.securitesociale.dao.AssureDAO;
import com.securitesociale.dao.FeuilleMaladieDAO;
import com.securitesociale.dao.MedecinDAO;
import com.securitesociale.dao.RemboursementDAO;
import com.securitesociale.service.AuthService;
import com.securitesociale.util.NavigationUtil;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Contrôleur du tableau de bord Agent SS.
 * Charge les sous-vues dans la zone contentArea.
 */
public class AdminDashboardController {

    @FXML private AnchorPane contentArea;
    @FXML private Label kpiAssures;
    @FXML private Label kpiMedecins;
    @FXML private Label kpiFeuilles;
    @FXML private Label kpiRemboursements;

    private final AssureDAO assureDAO = new AssureDAO();
    private final MedecinDAO medecinDAO = new MedecinDAO();
    private final FeuilleMaladieDAO feuilleDAO = new FeuilleMaladieDAO();
    private final RemboursementDAO remboursementDAO = new RemboursementDAO();

    @FXML
    public void initialize() {
        chargerKPI();
    }

    private void chargerKPI() {
        new Thread(() -> {
            int nbAssures  = assureDAO.compter();
            int nbMedecins = medecinDAO.compter();
            int nbFeuilles = feuilleDAO.compterEnAttente();
            BigDecimal totalRemb = remboursementDAO.totalRembourse();

            Platform.runLater(() -> {
                if (kpiAssures != null)       kpiAssures.setText(String.valueOf(nbAssures));
                if (kpiMedecins != null)      kpiMedecins.setText(String.valueOf(nbMedecins));
                if (kpiFeuilles != null)      kpiFeuilles.setText(String.valueOf(nbFeuilles));
                if (kpiRemboursements != null) kpiRemboursements.setText(totalRemb.toPlainString() + " FCFA");
            });
        }).start();
    }

    // ── Navigation latérale ───────────────────────────────────────

    @FXML private void handleRegisterInsured(ActionEvent e)  { chargerSousVue("/fxml/RegisterAssure.fxml"); }
    @FXML private void handleViewInsureds(ActionEvent e)     { chargerSousVue("/fxml/ListeAssures.fxml"); }
    @FXML private void handleRegisterDoctor(ActionEvent e)   { chargerSousVue("/fxml/RegisterMedecin.fxml"); }
    @FXML private void handleViewDoctors(ActionEvent e)      { chargerSousVue("/fxml/ListeMedecins.fxml"); }
    @FXML private void handleRemboursements(ActionEvent e)   { chargerSousVue("/fxml/ListeRemboursements.fxml"); }
    @FXML private void handleJournalAudit(ActionEvent e)     { chargerSousVue("/fxml/JournalAudit.fxml"); }

    @FXML
    private void handleLogout(ActionEvent e) {
        new AuthService().deconnecter();
        NavigationUtil.naviguerVers("/fxml/Login.fxml", "Connexion");
    }

    // ── Chargement de sous-vue ─────────────────────────────────────
    private void chargerSousVue(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            contentArea.getChildren().setAll(root);
            AnchorPane.setTopAnchor(root, 0.0);
            AnchorPane.setBottomAnchor(root, 0.0);
            AnchorPane.setLeftAnchor(root, 0.0);
            AnchorPane.setRightAnchor(root, 0.0);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
