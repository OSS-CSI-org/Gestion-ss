package com.securitesociale.controller;

import com.securitesociale.model.Medecin;
import com.securitesociale.service.AuthService;
import com.securitesociale.util.NavigationUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

/**
 * Contrôleur du tableau de bord Médecin.
 * Adapte les boutons selon le type de médecin (généraliste/spécialiste).
 */
public class DoctorDashboardController {

    @FXML private Label labelNomMedecin;
    @FXML private Label labelTypeMedecin;
    @FXML private AnchorPane contentArea;
    @FXML private VBox btnGroupGeneraliste; // boutons spécifiques généraliste
    @FXML private VBox btnGroupSpecialiste; // boutons spécifiques spécialiste

    private Medecin medecinConnecte;

    /**
     * Appelé par LoginController après authentification.
     */
    public void initialiser(Medecin medecin) {
        this.medecinConnecte = medecin;
        labelNomMedecin.setText("Dr. " + medecin.getPrenom() + " " + medecin.getNom());
        labelTypeMedecin.setText(medecin.isSpecialiste()
                ? "Spécialiste — " + medecin.getNomSpecialite()
                : "Médecin Généraliste");

        // Afficher/masquer les boutons selon le rôle
        if (btnGroupGeneraliste != null)
            btnGroupGeneraliste.setVisible(medecin.isGeneraliste());
        if (btnGroupSpecialiste != null)
            btnGroupSpecialiste.setVisible(medecin.isSpecialiste());
    }

    // ── Navigation ────────────────────────────────────────────────

    @FXML private void handleNouvelleConsultation(ActionEvent e) {
        chargerSousVue("/fxml/NouvelleConsultation.fxml");
    }

    @FXML private void handleMesFeuilles(ActionEvent e) {
        chargerSousVue("/fxml/MesFeuilles.fxml");
    }

    @FXML private void handleChangerMotDePasse(ActionEvent e) {
        ChangePasswordController ctrl = chargerSousVue("/fxml/ChangePassword.fxml");
        if (ctrl != null && medecinConnecte != null) {
            ctrl.initialiser(medecinConnecte.getNumMedecin());
        }
    }

    @FXML
    private void handleLogout(ActionEvent e) {
        new AuthService().deconnecter();
        NavigationUtil.naviguerVers("/fxml/Login.fxml", "Connexion");
    }

    // ── Chargement de sous-vue ─────────────────────────────────────
    @SuppressWarnings("unchecked")
    private <T> T chargerSousVue(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            contentArea.getChildren().setAll(root);
            AnchorPane.setTopAnchor(root, 0.0);
            AnchorPane.setBottomAnchor(root, 0.0);
            AnchorPane.setLeftAnchor(root, 0.0);
            AnchorPane.setRightAnchor(root, 0.0);
            return loader.getController();
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public Medecin getMedecinConnecte() { return medecinConnecte; }
}
