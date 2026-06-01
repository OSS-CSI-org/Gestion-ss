package com.securitesociale.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class FeuilleMaladie {
    private final IntegerProperty numFeuille = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> dateEmission = new SimpleObjectProperty<>();
    private final StringProperty statut = new SimpleStringProperty("EN_ATTENTE");
    private final IntegerProperty numConsultation = new SimpleIntegerProperty();
    private final StringProperty nomAssure = new SimpleStringProperty();
    private final StringProperty nomMedecin = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dateConsult = new SimpleObjectProperty<>();
    private final StringProperty diagnostic = new SimpleStringProperty();

    public FeuilleMaladie() {}

    public FeuilleMaladie(int numFeuille, LocalDate dateEmission, String statut,
                          int numConsultation, String nomAssure, String nomMedecin,
                          LocalDate dateConsult, String diagnostic) {
        this.numFeuille.set(numFeuille);
        this.dateEmission.set(dateEmission);
        this.statut.set(statut);
        this.numConsultation.set(numConsultation);
        this.nomAssure.set(nomAssure);
        this.nomMedecin.set(nomMedecin);
        this.dateConsult.set(dateConsult);
        this.diagnostic.set(diagnostic);
    }

    public IntegerProperty numFeuilleProperty() { return numFeuille; }
    public ObjectProperty<LocalDate> dateEmissionProperty() { return dateEmission; }
    public StringProperty statutProperty() { return statut; }
    public IntegerProperty numConsultationProperty() { return numConsultation; }
    public StringProperty nomAssureProperty() { return nomAssure; }
    public StringProperty nomMedecinProperty() { return nomMedecin; }
    public ObjectProperty<LocalDate> dateConsultProperty() { return dateConsult; }
    public StringProperty diagnosticProperty() { return diagnostic; }

    public int getNumFeuille() { return numFeuille.get(); }
    public void setNumFeuille(int v) { numFeuille.set(v); }
    public LocalDate getDateEmission() { return dateEmission.get(); }
    public void setDateEmission(LocalDate v) { dateEmission.set(v); }
    public String getStatut() { return statut.get(); }
    public void setStatut(String v) { statut.set(v); }
    public int getNumConsultation() { return numConsultation.get(); }
    public void setNumConsultation(int v) { numConsultation.set(v); }
    public String getNomAssure() { return nomAssure.get(); }
    public void setNomAssure(String v) { nomAssure.set(v); }
    public String getNomMedecin() { return nomMedecin.get(); }
    public void setNomMedecin(String v) { nomMedecin.set(v); }
    public LocalDate getDateConsult() { return dateConsult.get(); }
    public void setDateConsult(LocalDate v) { dateConsult.set(v); }
    public String getDiagnostic() { return diagnostic.get(); }
    public void setDiagnostic(String v) { diagnostic.set(v); }
}
