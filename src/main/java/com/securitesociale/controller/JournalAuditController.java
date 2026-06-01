package com.securitesociale.controller;

import com.securitesociale.dao.LogDAO;
import com.securitesociale.model.LogEntry;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

/**
 * Contrôleur du journal d'audit — accessible Agent SS uniquement.
 */
public class JournalAuditController {

    @FXML private TableView<LogEntry> tableLogs;
    @FXML private TableColumn<LogEntry, Integer> colId;
    @FXML private TableColumn<LogEntry, String> colUtilisateur;
    @FXML private TableColumn<LogEntry, String> colAction;
    @FXML private TableColumn<LogEntry, String> colDetails;
    @FXML private TableColumn<LogEntry, String> colDate;
    @FXML private TextField rechercheField;
    @FXML private Label labelTotal;

    private final LogDAO logDAO = new LogDAO();
    private final ObservableList<LogEntry> liste = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUtilisateur.setCellValueFactory(new PropertyValueFactory<>("utilisateur"));
        colAction.setCellValueFactory(new PropertyValueFactory<>("action"));
        colDetails.setCellValueFactory(new PropertyValueFactory<>("details"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        tableLogs.setItems(liste);

        rechercheField.textProperty().addListener((obs, o, val) -> {
            if (val.isBlank()) chargerDonnees(); else rechercherLogs(val);
        });
        chargerDonnees();
    }

    private void chargerDonnees() {
        new Thread(() -> {
            List<LogEntry> data = logDAO.listerTous(500);
            Platform.runLater(() -> {
                liste.setAll(data);
                if (labelTotal != null) labelTotal.setText("Entrées affichées : " + data.size());
            });
        }).start();
    }

    private void rechercherLogs(String terme) {
        new Thread(() -> {
            List<LogEntry> data = logDAO.rechercher(terme);
            Platform.runLater(() -> liste.setAll(data));
        }).start();
    }

    @FXML private void handleActualiser(ActionEvent e) { chargerDonnees(); }
}
