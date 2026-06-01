package com.securitesociale.controller;

import com.securitesociale.dao.AssureDAO;
import com.securitesociale.dao.MedecinDAO;
import com.securitesociale.model.Assure;
import com.securitesociale.model.Medecin;
import com.securitesociale.service.LogService;
import com.securitesociale.util.AlertUtil;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

/**
 * Contrôleur pour l'inscription d'un assuré.
 */
public class RegisterAssureController {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private DatePicker dateNaissancePicker;
    @FXML private ComboBox<String> sexeCombo;
    @FXML private TextField numCompteBancaireField;
    @FXML private ComboBox<Medecin> medecinTraitantCombo;

    private final AssureDAO assureDAO = new AssureDAO();
    private final MedecinDAO medecinDAO = new MedecinDAO();

    @FXML
    public void initialize() {
        sexeCombo.setItems(FXCollections.observableArrayList("M", "F"));
        chargerMedecins();
    }

    private void chargerMedecins() {
        new Thread(() -> {
            List<Medecin> medecins = medecinDAO.listerTous();
            Platform.runLater(() -> {
                medecinTraitantCombo.setItems(FXCollections.observableArrayList(medecins));
                medecinTraitantCombo.setConverter(new javafx.util.StringConverter<>() {
                    @Override public String toString(Medecin m) {
                        return m != null ? "Dr. " + m.getNomComplet() : "";
                    }
                    @Override public Medecin fromString(String s) { return null; }
                });
            });
        }).start();
    }

    @FXML
    private void handleEnregistrer(ActionEvent e) {
        if (!validerChamps()) return;

        Assure a = new Assure();
        a.setNom(nomField.getText().trim().toUpperCase());
        a.setPrenom(prenomField.getText().trim());
        a.setEmail(emailField.getText().trim());
        a.setDateNaissance(dateNaissancePicker.getValue());
        a.setSexe(sexeCombo.getValue());
        a.setNumCompteBancaire(numCompteBancaireField.getText().trim());
        Medecin m = medecinTraitantCombo.getValue();
        if (m != null) a.setNumMedecinTraitant(m.getNumMedecin());

        boolean ok = assureDAO.creer(a);
        if (ok) {
            LogService.log(LogService.CREATE_ASSURE, "Assuré créé : " + a.getNomComplet());
            AlertUtil.info("Succès", "Assuré " + a.getNomComplet() + " enregistré avec succès.");
            handleEffacer(null);
        } else {
            AlertUtil.erreur("Erreur", "Impossible d'enregistrer l'assuré.");
        }
    }

    @FXML
    private void handleEffacer(ActionEvent e) {
        nomField.clear(); prenomField.clear(); emailField.clear();
        dateNaissancePicker.setValue(null); sexeCombo.setValue(null);
        numCompteBancaireField.clear(); medecinTraitantCombo.setValue(null);
    }

    private boolean validerChamps() {
        if (nomField.getText().isBlank() || prenomField.getText().isBlank()) {
            AlertUtil.avertissement("Champs obligatoires", "Le nom et le prénom sont requis.");
            return false;
        }
        return true;
    }
}
