package com.securitesociale.controller;

import com.securitesociale.dao.MedecinDAO;
import com.securitesociale.service.LogService;
import com.securitesociale.util.AlertUtil;
import com.securitesociale.util.PasswordUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;

/**
 * Contrôleur du formulaire de changement de mot de passe.
 * Inclut la barre de force du mot de passe (Faible/Moyen/Fort).
 */
public class ChangePasswordController {

    @FXML private PasswordField ancienMdpField;
    @FXML private PasswordField nouveauMdpField;
    @FXML private PasswordField confirmMdpField;
    @FXML private Label labelForce;
    @FXML private ProgressBar barreForce;
    @FXML private Label labelRegles;

    private int numMedecin;
    private final MedecinDAO medecinDAO = new MedecinDAO();

    public void initialiser(int numMedecin) {
        this.numMedecin = numMedecin;
    }

    @FXML
    public void initialize() {
        if (labelRegles != null) {
            labelRegles.setText("Le mot de passe doit contenir au moins 8 caractères,\n" +
                    "une majuscule, un chiffre et un caractère spécial.");
        }
        if (nouveauMdpField != null) {
            nouveauMdpField.textProperty().addListener((obs, o, val) -> mettreAJourForce(val));
        }
    }

    private void mettreAJourForce(String password) {
        int force = PasswordUtil.evaluerForce(password);
        if (barreForce != null) barreForce.setProgress(force / 3.0);
        if (labelForce != null) {
            switch (force) {
                case 0 -> { labelForce.setText(""); }
                case 1 -> { labelForce.setText("Faible"); labelForce.setTextFill(Color.RED); }
                case 2 -> { labelForce.setText("Moyen"); labelForce.setTextFill(Color.ORANGE); }
                case 3 -> { labelForce.setText("Fort"); labelForce.setTextFill(Color.GREEN); }
            }
        }
    }

    @FXML
    private void handleChanger(ActionEvent e) {
        String ancien = ancienMdpField.getText();
        String nouveau = nouveauMdpField.getText();
        String confirm = confirmMdpField.getText();

        if (ancien.isBlank() || nouveau.isBlank() || confirm.isBlank()) {
            AlertUtil.avertissement("Champs requis", "Tous les champs sont obligatoires."); return;
        }
        if (!nouveau.equals(confirm)) {
            AlertUtil.erreur("Erreur", "Le nouveau mot de passe et sa confirmation ne correspondent pas."); return;
        }
        if (!PasswordUtil.validerComplexite(nouveau)) {
            AlertUtil.avertissement("Mot de passe faible",
                    "Le mot de passe doit contenir au moins 8 caractères, une majuscule, un chiffre et un caractère spécial.");
            return;
        }

        // Vérifier l'ancien mot de passe
        medecinDAO.trouverParId(numMedecin).ifPresentOrElse(medecin -> {
            if (!PasswordUtil.verify(ancien, medecin.getMotDePasse())) {
                AlertUtil.erreur("Ancien mot de passe", "L'ancien mot de passe est incorrect.");
                return;
            }
            String hash = PasswordUtil.hash(nouveau);
            if (medecinDAO.changerMotDePasse(numMedecin, hash)) {
                LogService.log(LogService.CHANGE_PASSWORD, "Mot de passe changé pour médecin #" + numMedecin);
                AlertUtil.info("Succès", "Mot de passe changé avec succès.");
                ancienMdpField.clear(); nouveauMdpField.clear(); confirmMdpField.clear();
                if (barreForce != null) barreForce.setProgress(0);
                if (labelForce != null) labelForce.setText("");
            } else {
                AlertUtil.erreur("Erreur", "Impossible de changer le mot de passe.");
            }
        }, () -> AlertUtil.erreur("Erreur", "Médecin introuvable."));
    }
}
