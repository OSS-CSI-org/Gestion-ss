package com.securitesociale.controller;

import com.securitesociale.config.DatabaseManager;
import com.securitesociale.dao.FeuilleMaladieDAO;
import com.securitesociale.model.FeuilleMaladie;
import com.securitesociale.service.LogService;
import com.securitesociale.service.RemboursementService;
import com.securitesociale.util.AlertUtil;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

/**
 * Contrôleur de la liste des feuilles en attente de remboursement (Agent SS).
 */
public class ListeRemboursementsController {

    @FXML private TableView<FeuilleMaladie> tableFeuilles;
    @FXML private TableColumn<FeuilleMaladie, Integer> colNum;
    @FXML private TableColumn<FeuilleMaladie, String> colDateEmission;
    @FXML private TableColumn<FeuilleMaladie, String> colAssure;
    @FXML private TableColumn<FeuilleMaladie, String> colMedecin;
    @FXML private TableColumn<FeuilleMaladie, String> colStatut;
    @FXML private TextArea labelRecap;
    @FXML private ComboBox<String> modeReglementCombo;
    @FXML private Label labelMontantCalcule;
    @FXML private VBox panneauEtapes;
    @FXML private Label labelEtape;
    @FXML private ProgressBar barreProgression;

    private final FeuilleMaladieDAO feuilleDAO = new FeuilleMaladieDAO();
    private final RemboursementService remboursementService = new RemboursementService();
    private final ObservableList<FeuilleMaladie> liste = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colNum.setCellValueFactory(new PropertyValueFactory<>("numFeuille"));
        colDateEmission.setCellValueFactory(new PropertyValueFactory<>("dateEmission"));
        colAssure.setCellValueFactory(new PropertyValueFactory<>("nomAssure"));
        colMedecin.setCellValueFactory(new PropertyValueFactory<>("nomMedecin"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        tableFeuilles.setItems(liste);

        if (modeReglementCombo != null)
            modeReglementCombo.setItems(FXCollections.observableArrayList("VIREMENT", "CASH"));

        tableFeuilles.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel != null) afficherRecapitulatif(sel);
        });

        if (panneauEtapes != null) {
            panneauEtapes.setVisible(false);
            panneauEtapes.setManaged(false);
        }
        chargerDonnees();
    }

    private void chargerDonnees() {
        new Thread(() -> {
            List<FeuilleMaladie> data = feuilleDAO.listerEnAttente();
            Platform.runLater(() -> liste.setAll(data));
        }).start();
    }

    private void afficherRecapitulatif(FeuilleMaladie feuille) {
        new Thread(() -> {
            String typeMedecin = getTypeMedecinParConsultation(feuille.getNumConsultation());
            BigDecimal montant = remboursementService.calculerMontant(typeMedecin);
            String mode = modeReglementCombo != null && modeReglementCombo.getValue() != null
                    ? modeReglementCombo.getValue() : "VIREMENT";
            String recap = remboursementService.getRecapitulatif(typeMedecin, mode);
            Platform.runLater(() -> {
                if (labelMontantCalcule != null)
                    labelMontantCalcule.setText(montant.toPlainString() + " FCFA");
                if (labelRecap != null)
                    labelRecap.setText(recap);
            });
        }).start();
    }

    /**
     * Récupère le type de médecin lié à une consultation via la BD.
     */
    private String getTypeMedecinParConsultation(int numConsultation) {
        String sql = "SELECT m.type_medecin FROM consultations c " +
                     "JOIN medecins m ON c.num_medecin = m.num_medecin " +
                     "WHERE c.num_consultation = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numConsultation);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("type_medecin");
            }
        } catch (Exception e) {
            System.err.println("Erreur type médecin : " + e.getMessage());
        }
        return "GENERALISTE"; // valeur par défaut sécurisée
    }

    @FXML
    private void handleTraiter(ActionEvent e) {
        FeuilleMaladie sel = tableFeuilles.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.avertissement("Sélection", "Sélectionnez une feuille à traiter.");
            return;
        }
        if (modeReglementCombo == null || modeReglementCombo.getValue() == null) {
            AlertUtil.avertissement("Mode règlement", "Choisissez un mode de règlement.");
            return;
        }
        if (!AlertUtil.confirmer("Confirmer remboursement",
                "Traiter le remboursement pour la feuille N°" + sel.getNumFeuille() +
                "\nAssuré : " + sel.getNomAssure() +
                "\nMode : " + modeReglementCombo.getValue())) return;

        String mode = modeReglementCombo.getValue();
        new Thread(() -> {
            String typeMedecin = getTypeMedecinParConsultation(sel.getNumConsultation());
            Platform.runLater(() -> simulerVirement(sel.getNumFeuille(), typeMedecin, mode));
        }).start();
    }

    private void simulerVirement(int numFeuille, String typeMedecin, String mode) {
        if (panneauEtapes != null) {
            panneauEtapes.setVisible(true);
            panneauEtapes.setManaged(true);
        }
        String[] etapes = {
            "Vérification des données...",
            "Connexion au système bancaire...",
            "Traitement du " + mode.toLowerCase() + "...",
            "Confirmation finale..."
        };
        double[] progres = {0.25, 0.5, 0.75, 1.0};

        new Thread(() -> {
            for (int i = 0; i < etapes.length; i++) {
                final int idx = i;
                Platform.runLater(() -> {
                    if (labelEtape != null) labelEtape.setText(etapes[idx]);
                    if (barreProgression != null) barreProgression.setProgress(progres[idx]);
                });
                try { Thread.sleep(700); } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
            boolean ok = remboursementService.traiterRemboursement(numFeuille, typeMedecin, mode);
            Platform.runLater(() -> {
                if (panneauEtapes != null) {
                    panneauEtapes.setVisible(false);
                    panneauEtapes.setManaged(false);
                }
                if (ok) {
                    LogService.log(LogService.CREATE_REMBOURSEMENT,
                            "Remboursement effectué feuille #" + numFeuille);
                    AlertUtil.info("Remboursement effectué",
                            "Le remboursement a été traité avec succès !\nUne facture PDF a été générée dans le dossier 'factures/'.");
                    chargerDonnees();
                    if (labelRecap != null) labelRecap.setText("");
                    if (labelMontantCalcule != null) labelMontantCalcule.setText("");
                } else {
                    AlertUtil.erreur("Erreur", "Impossible de traiter ce remboursement.");
                }
            });
        }).start();
    }

    @FXML private void handleActualiser(ActionEvent e) { chargerDonnees(); }
}
