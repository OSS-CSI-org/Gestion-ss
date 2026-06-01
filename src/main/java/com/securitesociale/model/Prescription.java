package com.securitesociale.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Prescription {
    private final IntegerProperty numPrescription = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> datePrescription = new SimpleObjectProperty<>();
    private final StringProperty type = new SimpleStringProperty();
    private final StringProperty contenu = new SimpleStringProperty();
    private final IntegerProperty numConsultation = new SimpleIntegerProperty();
    private final StringProperty codeMedicament = new SimpleStringProperty();
    private final StringProperty nomMedicament = new SimpleStringProperty();
    private final StringProperty posologie = new SimpleStringProperty();
    private final StringProperty typeExamen = new SimpleStringProperty();
    private final StringProperty motifMedical = new SimpleStringProperty();
    private final IntegerProperty numSpecialiste = new SimpleIntegerProperty(0);
    private final StringProperty nomSpecialiste = new SimpleStringProperty();

    public Prescription() {}

    public int getNumPrescription() { return numPrescription.get(); }
    public void setNumPrescription(int v) { numPrescription.set(v); }
    public LocalDate getDatePrescription() { return datePrescription.get(); }
    public void setDatePrescription(LocalDate v) { datePrescription.set(v); }
    public String getType() { return type.get(); }
    public void setType(String v) { type.set(v); }
    public String getContenu() { return contenu.get(); }
    public void setContenu(String v) { contenu.set(v); }
    public int getNumConsultation() { return numConsultation.get(); }
    public void setNumConsultation(int v) { numConsultation.set(v); }
    public String getCodeMedicament() { return codeMedicament.get(); }
    public void setCodeMedicament(String v) { codeMedicament.set(v); }
    public String getNomMedicament() { return nomMedicament.get(); }
    public void setNomMedicament(String v) { nomMedicament.set(v); }
    public String getPosologie() { return posologie.get(); }
    public void setPosologie(String v) { posologie.set(v); }
    public String getTypeExamen() { return typeExamen.get(); }
    public void setTypeExamen(String v) { typeExamen.set(v); }
    public String getMotifMedical() { return motifMedical.get(); }
    public void setMotifMedical(String v) { motifMedical.set(v); }
    public int getNumSpecialiste() { return numSpecialiste.get(); }
    public void setNumSpecialiste(int v) { numSpecialiste.set(v); }
    public String getNomSpecialiste() { return nomSpecialiste.get(); }
    public void setNomSpecialiste(String v) { nomSpecialiste.set(v); }

    public IntegerProperty numPrescriptionProperty() { return numPrescription; }
    public ObjectProperty<LocalDate> datePrescriptionProperty() { return datePrescription; }
    public StringProperty typeProperty() { return type; }
    public StringProperty nomMedicamentProperty() { return nomMedicament; }
    public StringProperty posologieProperty() { return posologie; }
    public StringProperty nomSpecialisteProperty() { return nomSpecialiste; }
}
