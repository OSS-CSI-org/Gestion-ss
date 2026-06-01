package com.securitesociale.controller;

import com.securitesociale.dao.MedecinDAO;
import com.securitesociale.model.Medecin;
import com.securitesociale.service.LogService;
import com.securitesociale.util.AlertUtil;
import com.securitesociale.util.PasswordUtil;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegisterMedecinController {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private DatePicker dateNaissancePicker;
    @FXML private ComboBox<String> sexeCombo;
    @FXML private TextField loginField;
    @FXML private ComboBox<String> typeMedecinCombo;
    @FXML private TextField typeFormationField;   // généraliste
    @FXML private TextField nomSpecialiteField;   // spécialiste
    @FXML private Label labelMdpGenere;
    @FXML private Label labelFormationLabel;
    @FXML private Label labelSpecialiteLabel;

    private final MedecinDAO medecinDAO = new MedecinDAO();

    @FXML
    public void initialize() {
        sexeCombo.setItems(FXCollections.observableArrayList("M", "F"));
        typeMedecinCombo.setItems(FXCollections.observableArrayList("GENERALISTE", "SPECIALISTE"));
        typeMedecinCombo.valueProperty().addListener((obs, old, val) -> adapterFormulaire(val));
        adapterFormulaire("GENERALISTE");
    }

    private void adapterFormulaire(String type) {
        boolean estSpecialiste = "SPECIALISTE".equalsIgnoreCase(type);
        if (typeFormationField != null) typeFormationField.setVisible(!estSpecialiste);
        if (nomSpecialiteField != null) nomSpecialiteField.setVisible(estSpecialiste);
        if (labelFormationLabel != null) labelFormationLabel.setVisible(!estSpecialiste);
        if (labelSpecialiteLabel != null) labelSpecialiteLabel.setVisible(estSpecialiste);
    }

    @FXML
    private void handleEnregistrer(ActionEvent e) {
        if (nomField.getText().isBlank() || prenomField.getText().isBlank() || loginField.getText().isBlank()) {
            AlertUtil.avertissement("Champs requis", "Nom, prénom et login sont obligatoires.");
            return;
        }
        if (typeMedecinCombo.getValue() == null) {
            AlertUtil.avertissement("Type requis", "Sélectionnez le type de médecin.");
            return;
        }

        String mdpDefaut = PasswordUtil.genererMotDePasseDefaut();
        Medecin m = new Medecin();
        m.setNom(nomField.getText().trim().toUpperCase());
        m.setPrenom(prenomField.getText().trim());
        m.setEmail(emailField.getText().trim());
        m.setDateNaissance(dateNaissancePicker.getValue());
        m.setSexe(sexeCombo.getValue());
        m.setLogin(loginField.getText().trim().toLowerCase());
        m.setMotDePasse(PasswordUtil.hash(mdpDefaut));
        m.setTypeMedecin(typeMedecinCombo.getValue());
        m.setTypeFormation(typeFormationField != null ? typeFormationField.getText().trim() : "");
        m.setNomSpecialite(nomSpecialiteField != null ? nomSpecialiteField.getText().trim() : "");
        m.setActif(true);

        if (medecinDAO.creer(m)) {
            LogService.log(LogService.CREATE_MEDECIN, "Médecin créé : " + m.getNomComplet());
            if (labelMdpGenere != null)
                labelMdpGenere.setText("Mot de passe provisoire : " + mdpDefaut);
            AlertUtil.info("Médecin enregistré",
                    "Dr. " + m.getNomComplet() + " enregistré.\nMot de passe provisoire : " + mdpDefaut);
            handleEffacer(null);
        } else {
            AlertUtil.erreur("Erreur", "Impossible d'enregistrer le médecin. Login déjà utilisé ?");
        }
    }

    @FXML
    private void handleEffacer(ActionEvent e) {
        nomField.clear(); prenomField.clear(); emailField.clear();
        loginField.clear(); dateNaissancePicker.setValue(null);
        sexeCombo.setValue(null); typeMedecinCombo.setValue(null);
        if (typeFormationField != null) typeFormationField.clear();
        if (nomSpecialiteField != null) nomSpecialiteField.clear();
        if (labelMdpGenere != null) labelMdpGenere.setText("");
    }
}
