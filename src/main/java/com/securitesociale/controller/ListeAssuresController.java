package com.securitesociale.controller;

import com.securitesociale.dao.AssureDAO;
import com.securitesociale.model.Assure;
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

public class ListeAssuresController {

    @FXML private TableView<Assure> tableAssures;
    @FXML private TableColumn<Assure, Integer> colNum;
    @FXML private TableColumn<Assure, String> colNom;
    @FXML private TableColumn<Assure, String> colPrenom;
    @FXML private TableColumn<Assure, String> colEmail;
    @FXML private TableColumn<Assure, String> colSexe;
    @FXML private TableColumn<Assure, String> colMedecin;
    @FXML private TextField rechercheField;
    @FXML private Label labelTotal;

    private final AssureDAO assureDAO = new AssureDAO();
    private final ObservableList<Assure> liste = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colNum.setCellValueFactory(new PropertyValueFactory<>("numAssure"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colSexe.setCellValueFactory(new PropertyValueFactory<>("sexe"));
        colMedecin.setCellValueFactory(new PropertyValueFactory<>("nomMedecinTraitant"));
        tableAssures.setItems(liste);

        rechercheField.textProperty().addListener((obs, old, val) -> chargerDonnees(val));
        chargerDonnees("");
    }

    private void chargerDonnees(String terme) {
        new Thread(() -> {
            List<Assure> data = terme.isBlank() ? assureDAO.listerTous() : assureDAO.rechercher(terme);
            Platform.runLater(() -> {
                liste.setAll(data);
                if (labelTotal != null) labelTotal.setText("Total : " + data.size() + " assuré(s)");
            });
        }).start();
    }

    @FXML
    private void handleSupprimer(ActionEvent e) {
        Assure selected = tableAssures.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertUtil.avertissement("Sélection", "Veuillez sélectionner un assuré."); return; }
        if (!AlertUtil.confirmer("Confirmation", "Supprimer l'assuré " + selected.getNomComplet() + " ?")) return;
        if (assureDAO.supprimer(selected.getNumAssure())) {
            LogService.log(LogService.DELETE_ASSURE, "Assuré supprimé : " + selected.getNomComplet());
            liste.remove(selected);
            AlertUtil.info("Succès", "Assuré supprimé.");
        } else {
            AlertUtil.erreur("Erreur", "Impossible de supprimer cet assuré (consultations liées ?).");
        }
    }

    @FXML private void handleActualiser(ActionEvent e) { chargerDonnees(rechercheField.getText()); }
}
