package com.securitesociale.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Consultation {
    private final IntegerProperty numConsultation = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> dateConsult = new SimpleObjectProperty<>();
    private final StringProperty motif = new SimpleStringProperty();
    private final StringProperty diagnostic = new SimpleStringProperty();
    private final IntegerProperty numMedecin = new SimpleIntegerProperty();
    private final IntegerProperty numAssure = new SimpleIntegerProperty();
    private final StringProperty nomMedecin = new SimpleStringProperty();
    private final StringProperty nomAssure = new SimpleStringProperty();

    public Consultation() {}

    public Consultation(int numConsultation, LocalDate dateConsult, String motif, String diagnostic,
                        int numMedecin, int numAssure, String nomMedecin, String nomAssure) {
        this.numConsultation.set(numConsultation);
        this.dateConsult.set(dateConsult);
        this.motif.set(motif);
        this.diagnostic.set(diagnostic);
        this.numMedecin.set(numMedecin);
        this.numAssure.set(numAssure);
        this.nomMedecin.set(nomMedecin);
        this.nomAssure.set(nomAssure);
    }

    public IntegerProperty numConsultationProperty() { return numConsultation; }
    public ObjectProperty<LocalDate> dateConsultProperty() { return dateConsult; }
    public StringProperty motifProperty() { return motif; }
    public StringProperty diagnosticProperty() { return diagnostic; }
    public IntegerProperty numMedecinProperty() { return numMedecin; }
    public IntegerProperty numAssureProperty() { return numAssure; }
    public StringProperty nomMedecinProperty() { return nomMedecin; }
    public StringProperty nomAssureProperty() { return nomAssure; }

    public int getNumConsultation() { return numConsultation.get(); }
    public void setNumConsultation(int v) { numConsultation.set(v); }
    public LocalDate getDateConsult() { return dateConsult.get(); }
    public void setDateConsult(LocalDate v) { dateConsult.set(v); }
    public String getMotif() { return motif.get(); }
    public void setMotif(String v) { motif.set(v); }
    public String getDiagnostic() { return diagnostic.get(); }
    public void setDiagnostic(String v) { diagnostic.set(v); }
    public int getNumMedecin() { return numMedecin.get(); }
    public void setNumMedecin(int v) { numMedecin.set(v); }
    public int getNumAssure() { return numAssure.get(); }
    public void setNumAssure(int v) { numAssure.set(v); }
    public String getNomMedecin() { return nomMedecin.get(); }
    public void setNomMedecin(String v) { nomMedecin.set(v); }
    public String getNomAssure() { return nomAssure.get(); }
    public void setNomAssure(String v) { nomAssure.set(v); }
}
