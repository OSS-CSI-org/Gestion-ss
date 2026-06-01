package com.securitesociale.controller;

import com.securitesociale.dao.*;
import com.securitesociale.model.*;
import com.securitesociale.service.LogService;
import com.securitesociale.util.AlertUtil;
import com.securitesociale.util.SessionManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrôleur pour créer une consultation, une feuille de maladie et des prescriptions.
 * Accessible uniquement aux médecins connectés.
 */
public class NouvelleConsultationController {

    // Consultation
    @FXML private ComboBox<Assure> assureCombo;
    @FXML private DatePicker dateConsultPicker;
    @FXML private TextArea motifArea;
    @FXML private TextArea diagnosticArea;

    // Prescription médicament
    @FXML private TextField codeMedicamentField;
    @FXML private TextField nomMedicamentField;
    @FXML private TextField posologieField;

    // Prescription spécialiste (généraliste uniquement)
    @FXML private ComboBox<Medecin> specialisteCombo;
    @FXML private TextField typeExamenField;
    @FXML private TextArea motifMedicalArea;
    @FXML private VBox panneauSpecialiste;

    private final AssureDAO assureDAO = new AssureDAO();
    private final MedecinDAO medecinDAO = new MedecinDAO();
    private final ConsultationDAO consultationDAO = new ConsultationDAO();
    private final FeuilleMaladieDAO feuilleDAO = new FeuilleMaladieDAO();
    private final PrescriptionDAO prescriptionDAO = new PrescriptionDAO();

    @FXML
    public void initialize() {
        dateConsultPicker.setValue(LocalDate.now());

        // Masquer le panneau spécialiste pour les spécialistes
        if (panneauSpecialiste != null) {
            boolean estGeneraliste = SessionManager.getInstance().estGeneraliste();
            panneauSpecialiste.setVisible(estGeneraliste);
            panneauSpecialiste.setManaged(estGeneraliste);
        }

        chargerDonnees();
    }

    private void chargerDonnees() {
        new Thread(() -> {
            List<Assure> assures = assureDAO.listerTous();
            List<Medecin> specialistes = medecinDAO.listerSpecialistes();
            Platform.runLater(() -> {
                assureCombo.setItems(FXCollections.observableArrayList(assures));
                assureCombo.setConverter(new javafx.util.StringConverter<>() {
                    @Override public String toString(Assure a) {
                        return a != null ? a.getNomComplet() + " (N°" + a.getNumAssure() + ")" : "";
                    }
                    @Override public Assure fromString(String s) { return null; }
                });
                if (specialisteCombo != null) {
                    specialisteCombo.setItems(FXCollections.observableArrayList(specialistes));
                    specialisteCombo.setConverter(new javafx.util.StringConverter<>() {
                        @Override public String toString(Medecin m) {
                            return m != null ? "Dr. " + m.getNomComplet() + " — " + m.getNomSpecialite() : "";
                        }
                        @Override public Medecin fromString(String s) { return null; }
                    });
                }
            });
        }).start();
    }

    @FXML
    private void handleEnregistrer(ActionEvent e) {
        if (assureCombo.getValue() == null) {
            AlertUtil.avertissement("Assuré requis", "Sélectionnez l'assuré concerné."); return;
        }
        if (diagnosticArea.getText().isBlank()) {
            AlertUtil.avertissement("Diagnostic requis", "Renseignez le diagnostic."); return;
        }

        int numMedecin = SessionManager.getInstance().getIdMedecin();
        int numAssure = assureCombo.getValue().getNumAssure();

        // 1. Créer la consultation
        Consultation c = new Consultation();
        c.setDateConsult(dateConsultPicker.getValue() != null ? dateConsultPicker.getValue() : LocalDate.now());
        c.setMotif(motifArea.getText().trim());
        c.setDiagnostic(diagnosticArea.getText().trim());
        c.setNumMedecin(numMedecin);
        c.setNumAssure(numAssure);

        int numConsultation = consultationDAO.creer(c);
        if (numConsultation < 0) {
            AlertUtil.erreur("Erreur", "Impossible de créer la consultation."); return;
        }

        // 2. Créer la feuille de maladie
        int numFeuille = feuilleDAO.creer(numConsultation);
        LogService.log(LogService.CREATE_CONSULTATION,
                "Consultation créée #" + numConsultation + " pour assuré #" + numAssure);
        LogService.log(LogService.CREATE_FEUILLE,
                "Feuille de maladie #" + numFeuille + " créée (consultation #" + numConsultation + ")");

        // 3. Prescription médicament (optionnelle)
        if (!nomMedicamentField.getText().isBlank()) {
            Prescription p = new Prescription();
            p.setType("MEDICAMENT");
            p.setNumConsultation(numConsultation);
            p.setCodeMedicament(codeMedicamentField.getText().trim());
            p.setNomMedicament(nomMedicamentField.getText().trim());
            p.setPosologie(posologieField.getText().trim());
            p.setContenu("Médicament prescrit : " + p.getNomMedicament());
            prescriptionDAO.creer(p);
            LogService.log(LogService.CREATE_PRESCRIPTION,
                    "Prescription médicament : " + p.getNomMedicament());
        }

        // 4. Prescription spécialiste (optionnelle, généraliste seulement)
        if (specialisteCombo != null && specialisteCombo.getValue() != null
                && !typeExamenField.getText().isBlank()) {
            Prescription ps = new Prescription();
            ps.setType("CONSULTATION_SPECIALISTE");
            ps.setNumConsultation(numConsultation);
            ps.setTypeExamen(typeExamenField.getText().trim());
            ps.setMotifMedical(motifMedicalArea != null ? motifMedicalArea.getText().trim() : "");
            ps.setNumSpecialiste(specialisteCombo.getValue().getNumMedecin());
            ps.setContenu("Orientation spécialiste : " + specialisteCombo.getValue().getNomSpecialite());
            prescriptionDAO.creer(ps);
            LogService.log(LogService.CREATE_PRESCRIPTION,
                    "Orientation spécialiste : " + specialisteCombo.getValue().getNomComplet());
        }

        AlertUtil.info("Succès",
                "Consultation et feuille de maladie N°" + numFeuille + " créées avec succès !");
        handleEffacer(null);
    }

    @FXML
    private void handleEffacer(ActionEvent e) {
        assureCombo.setValue(null);
        dateConsultPicker.setValue(LocalDate.now());
        motifArea.clear(); diagnosticArea.clear();
        codeMedicamentField.clear(); nomMedicamentField.clear(); posologieField.clear();
        if (typeExamenField != null) typeExamenField.clear();
        if (motifMedicalArea != null) motifMedicalArea.clear();
        if (specialisteCombo != null) specialisteCombo.setValue(null);
    }
}
