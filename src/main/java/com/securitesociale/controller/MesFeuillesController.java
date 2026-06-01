package com.securitesociale.controller;

import com.securitesociale.dao.FeuilleMaladieDAO;
import com.securitesociale.model.FeuilleMaladie;
import com.securitesociale.util.SessionManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

/**
 * Contrôleur — liste des feuilles de maladie du médecin connecté.
 */
public class MesFeuillesController {

    @FXML private TableView<FeuilleMaladie> tableFeuilles;
    @FXML private TableColumn<FeuilleMaladie, Integer> colNum;
    @FXML private TableColumn<FeuilleMaladie, String> colDateEmission;
    @FXML private TableColumn<FeuilleMaladie, String> colStatut;
    @FXML private TableColumn<FeuilleMaladie, String> colAssure;
    @FXML private TableColumn<FeuilleMaladie, String> colDiagnostic;
    @FXML private ComboBox<String> filtreStatut;
    @FXML private Label labelTotal;

    private final FeuilleMaladieDAO feuilleDAO = new FeuilleMaladieDAO();
    private final ObservableList<FeuilleMaladie> liste = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colNum.setCellValueFactory(new PropertyValueFactory<>("numFeuille"));
        colDateEmission.setCellValueFactory(new PropertyValueFactory<>("dateEmission"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colAssure.setCellValueFactory(new PropertyValueFactory<>("nomAssure"));
        colDiagnostic.setCellValueFactory(new PropertyValueFactory<>("diagnostic"));
        tableFeuilles.setItems(liste);

        if (filtreStatut != null) {
            filtreStatut.setItems(FXCollections.observableArrayList("TOUS", "EN_ATTENTE", "VALIDEE", "REJETEE"));
            filtreStatut.setValue("TOUS");
            filtreStatut.valueProperty().addListener((obs, o, val) -> chargerDonnees(val));
        }
        chargerDonnees("TOUS");
    }

    private void chargerDonnees(String statut) {
        int numMedecin = SessionManager.getInstance().getIdMedecin();
        new Thread(() -> {
            List<FeuilleMaladie> data = feuilleDAO.listerParMedecin(numMedecin);
            if (statut != null && !"TOUS".equals(statut)) {
                data = data.stream().filter(f -> statut.equals(f.getStatut())).toList();
            }
            final List<FeuilleMaladie> finalData = data;
            Platform.runLater(() -> {
                liste.setAll(finalData);
                if (labelTotal != null) labelTotal.setText("Total : " + finalData.size() + " feuille(s)");
            });
        }).start();
    }

    @FXML private void handleActualiser(ActionEvent e) {
        chargerDonnees(filtreStatut != null ? filtreStatut.getValue() : "TOUS");
    }
}
