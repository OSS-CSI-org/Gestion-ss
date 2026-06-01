package com.securitesociale.controller;

import com.securitesociale.model.Medecin;
import com.securitesociale.service.AuthService;
import com.securitesociale.util.AlertUtil;
import com.securitesociale.util.NavigationUtil;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.Optional;

/**
 * Contrôleur de l'écran de connexion.
 * Différencie Agent SS et Médecins via des RadioButtons.
 */
public class LoginController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private RadioButton radioAgentSS;
    @FXML private RadioButton radioMedecin;
    @FXML private Button btnConnexion;
    @FXML private Label labelErreur;

    private final AuthService authService = new AuthService();
    private final ToggleGroup roleGroup = new ToggleGroup();

    @FXML
    public void initialize() {
        // Attacher le groupe programmatiquement (plus fiable que FXML pour ToggleGroup)
        radioAgentSS.setToggleGroup(roleGroup);
        radioMedecin.setToggleGroup(roleGroup);
        radioAgentSS.setSelected(true);

        labelErreur.setVisible(false);
        // Appuyer sur Entrée depuis le champ mot de passe déclenche la connexion
        passwordField.setOnAction(this::handleConnexion);
        loginField.setOnAction(this::handleConnexion);
    }

    @FXML
    private void handleConnexion(ActionEvent event) {
        String login = loginField.getText() != null ? loginField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";
        labelErreur.setVisible(false);

        if (login.isEmpty() || password.isEmpty()) {
            afficherErreur("Veuillez renseigner votre identifiant et mot de passe.");
            return;
        }

        btnConnexion.setDisable(true);
        btnConnexion.setText("Connexion...");

        boolean agentMode = radioAgentSS.isSelected();

        new Thread(() -> {
            if (agentMode) {
                boolean ok = authService.authentifierAgentSS(login, password);
                Platform.runLater(() -> {
                    btnConnexion.setDisable(false);
                    btnConnexion.setText("SE CONNECTER");
                    if (ok) {
                        NavigationUtil.naviguerVers("/fxml/AdminDashboard.fxml", "Tableau de bord — Agent SS");
                    } else {
                        afficherErreur("Identifiant ou mot de passe incorrect.");
                        passwordField.clear();
                    }
                });
            } else {
                Optional<Medecin> medecinOpt = authService.authentifierMedecin(login, password);
                Platform.runLater(() -> {
                    btnConnexion.setDisable(false);
                    btnConnexion.setText("SE CONNECTER");
                    if (medecinOpt.isPresent()) {
                        DoctorDashboardController ctrl = NavigationUtil.naviguerVers(
                                "/fxml/DoctorDashboard.fxml", "Tableau de bord Médecin");
                        if (ctrl != null) ctrl.initialiser(medecinOpt.get());
                    } else {
                        afficherErreur("Identifiant ou mot de passe incorrect.");
                        passwordField.clear();
                    }
                });
            }
        }).start();
    }

    private void afficherErreur(String message) {
        labelErreur.setText(message);
        labelErreur.setVisible(true);
    }
}
