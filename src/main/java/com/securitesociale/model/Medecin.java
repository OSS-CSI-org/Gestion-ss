package com.securitesociale.model;

import javafx.beans.property.*;
import java.time.LocalDate;

/**
 * Entité Médecin — généraliste ou spécialiste.
 */
public class Medecin {

    private final IntegerProperty numMedecin = new SimpleIntegerProperty();
    private final StringProperty nom = new SimpleStringProperty();
    private final StringProperty prenom = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dateNaissance = new SimpleObjectProperty<>();
    private final StringProperty sexe = new SimpleStringProperty();
    private final StringProperty login = new SimpleStringProperty();
    private String motDePasse; // non exposé en propriété JavaFX
    private final StringProperty typeMedecin = new SimpleStringProperty(); // GENERALISTE | SPECIALISTE
    private final StringProperty typeFormation = new SimpleStringProperty(); // généraliste uniquement
    private final StringProperty nomSpecialite = new SimpleStringProperty(); // spécialiste uniquement
    private final BooleanProperty actif = new SimpleBooleanProperty(true);

    public Medecin() {}

    public Medecin(int numMedecin, String nom, String prenom, String email,
                   LocalDate dateNaissance, String sexe, String login,
                   String motDePasse, String typeMedecin,
                   String typeFormation, String nomSpecialite, boolean actif) {
        this.numMedecin.set(numMedecin);
        this.nom.set(nom);
        this.prenom.set(prenom);
        this.email.set(email);
        this.dateNaissance.set(dateNaissance);
        this.sexe.set(sexe);
        this.login.set(login);
        this.motDePasse = motDePasse;
        this.typeMedecin.set(typeMedecin);
        this.typeFormation.set(typeFormation);
        this.nomSpecialite.set(nomSpecialite);
        this.actif.set(actif);
    }

    // ── Propriétés JavaFX ─────────────────────────────────────────
    public IntegerProperty numMedecinProperty() { return numMedecin; }
    public StringProperty nomProperty() { return nom; }
    public StringProperty prenomProperty() { return prenom; }
    public StringProperty emailProperty() { return email; }
    public ObjectProperty<LocalDate> dateNaissanceProperty() { return dateNaissance; }
    public StringProperty sexeProperty() { return sexe; }
    public StringProperty loginProperty() { return login; }
    public StringProperty typeMedecinProperty() { return typeMedecin; }
    public StringProperty typeFormationProperty() { return typeFormation; }
    public StringProperty nomSpecialiteProperty() { return nomSpecialite; }
    public BooleanProperty actifProperty() { return actif; }

    // ── Getters / Setters ─────────────────────────────────────────
    public int getNumMedecin() { return numMedecin.get(); }
    public void setNumMedecin(int v) { numMedecin.set(v); }

    public String getNom() { return nom.get(); }
    public void setNom(String v) { nom.set(v); }

    public String getPrenom() { return prenom.get(); }
    public void setPrenom(String v) { prenom.set(v); }

    public String getEmail() { return email.get(); }
    public void setEmail(String v) { email.set(v); }

    public LocalDate getDateNaissance() { return dateNaissance.get(); }
    public void setDateNaissance(LocalDate v) { dateNaissance.set(v); }

    public String getSexe() { return sexe.get(); }
    public void setSexe(String v) { sexe.set(v); }

    public String getLogin() { return login.get(); }
    public void setLogin(String v) { login.set(v); }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String v) { motDePasse = v; }

    public String getTypeMedecin() { return typeMedecin.get(); }
    public void setTypeMedecin(String v) { typeMedecin.set(v); }

    public String getTypeFormation() { return typeFormation.get(); }
    public void setTypeFormation(String v) { typeFormation.set(v); }

    public String getNomSpecialite() { return nomSpecialite.get(); }
    public void setNomSpecialite(String v) { nomSpecialite.set(v); }

    public boolean isActif() { return actif.get(); }
    public void setActif(boolean v) { actif.set(v); }

    public boolean isGeneraliste() { return "GENERALISTE".equalsIgnoreCase(typeMedecin.get()); }
    public boolean isSpecialiste() { return "SPECIALISTE".equalsIgnoreCase(typeMedecin.get()); }

    public String getNomComplet() { return prenom.get() + " " + nom.get(); }

    @Override
    public String toString() {
        return "Dr. " + getNomComplet() + (isSpecialiste() ? " (" + getNomSpecialite() + ")" : "");
    }
}
