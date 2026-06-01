package com.securitesociale.controller;

import com.securitesociale.dao.MedecinDAO;
import com.securitesociale.model.Medecin;
import com.securitesociale.service.LogService;
import com.securitesociale.util.AlertUtil;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class ListeMedecinsController {

    @FXML private TableView<Medecin> tableMedecins;
    @FXML private TableColumn<Medecin, Integer> colNum;
    @FXML private TableColumn<Medecin, String> colNom;
    @FXML private TableColumn<Medecin, String> colPrenom;
    @FXML private TableColumn<Medecin, String> colLogin;
    @FXML private TableColumn<Medecin, String> colType;
    @FXML private TableColumn<Medecin, String> colSpecialite;
    @FXML private TableColumn<Medecin, Boolean> colActif;
    @FXML private TextField rechercheField;
    @FXML private Label labelTotal;

    private final MedecinDAO medecinDAO = new MedecinDAO();
    private final ObservableList<Medecin> liste = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colNum.setCellValueFactory(new PropertyValueFactory<>("numMedecin"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colLogin.setCellValueFactory(new PropertyValueFactory<>("login"));
        colType.setCellValueFactory(new PropertyValueFactory<>("typeMedecin"));
        colSpecialite.setCellValueFactory(new PropertyValueFactory<>("nomSpecialite"));
        colActif.setCellValueFactory(new PropertyValueFactory<>("actif"));
        tableMedecins.setItems(liste);

        rechercheField.textProperty().addListener((obs, o, val) -> chargerDonnees(val));
        chargerDonnees("");
    }

    private void chargerDonnees(String terme) {
        new Thread(() -> {
            List<Medecin> data = terme.isBlank() ? medecinDAO.listerTous() : medecinDAO.rechercher(terme);
            Platform.runLater(() -> {
                liste.setAll(data);
                if (labelTotal != null) labelTotal.setText("Total : " + data.size() + " médecin(s)");
            });
        }).start();
    }

    @FXML
    private void handleDesactiver(ActionEvent e) {
        Medecin sel = tableMedecins.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtil.avertissement("Sélection", "Sélectionnez un médecin."); return; }
        if (!AlertUtil.confirmer("Confirmation", "Désactiver Dr. " + sel.getNomComplet() + " ?")) return;
        if (medecinDAO.desactiver(sel.getNumMedecin())) {
            LogService.log(LogService.DISABLE_MEDECIN, "Médecin désactivé : " + sel.getNomComplet());
            chargerDonnees(rechercheField.getText());
        }
    }

    @FXML private void handleActualiser(ActionEvent e) { chargerDonnees(rechercheField.getText()); }
}
