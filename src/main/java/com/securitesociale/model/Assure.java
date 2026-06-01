package com.securitesociale.model;

import javafx.beans.property.*;
import java.time.LocalDate;

/**
 * Entité Assuré — bénéficiaire de la sécurité sociale.
 */
public class Assure {

    private final IntegerProperty numAssure = new SimpleIntegerProperty();
    private final StringProperty nom = new SimpleStringProperty();
    private final StringProperty prenom = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dateNaissance = new SimpleObjectProperty<>();
    private final StringProperty sexe = new SimpleStringProperty();
    private final StringProperty numCompteBancaire = new SimpleStringProperty();
    private final IntegerProperty numMedecinTraitant = new SimpleIntegerProperty(0);
    private final StringProperty nomMedecinTraitant = new SimpleStringProperty(); // dénormalisé pour affichage

    public Assure() {}

    public Assure(int numAssure, String nom, String prenom, String email,
                  LocalDate dateNaissance, String sexe,
                  String numCompteBancaire, int numMedecinTraitant, String nomMedecinTraitant) {
        this.numAssure.set(numAssure);
        this.nom.set(nom);
        this.prenom.set(prenom);
        this.email.set(email);
        this.dateNaissance.set(dateNaissance);
        this.sexe.set(sexe);
        this.numCompteBancaire.set(numCompteBancaire);
        this.numMedecinTraitant.set(numMedecinTraitant);
        this.nomMedecinTraitant.set(nomMedecinTraitant);
    }

    // ── Propriétés JavaFX ─────────────────────────────────────────
    public IntegerProperty numAssureProperty() { return numAssure; }
    public StringProperty nomProperty() { return nom; }
    public StringProperty prenomProperty() { return prenom; }
    public StringProperty emailProperty() { return email; }
    public ObjectProperty<LocalDate> dateNaissanceProperty() { return dateNaissance; }
    public StringProperty sexeProperty() { return sexe; }
    public StringProperty numCompteBancaireProperty() { return numCompteBancaire; }
    public IntegerProperty numMedecinTraitantProperty() { return numMedecinTraitant; }
    public StringProperty nomMedecinTraitantProperty() { return nomMedecinTraitant; }

    // ── Getters / Setters ─────────────────────────────────────────
    public int getNumAssure() { return numAssure.get(); }
    public void setNumAssure(int v) { numAssure.set(v); }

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

    public String getNumCompteBancaire() { return numCompteBancaire.get(); }
    public void setNumCompteBancaire(String v) { numCompteBancaire.set(v); }

    public int getNumMedecinTraitant() { return numMedecinTraitant.get(); }
    public void setNumMedecinTraitant(int v) { numMedecinTraitant.set(v); }

    public String getNomMedecinTraitant() { return nomMedecinTraitant.get(); }
    public void setNomMedecinTraitant(String v) { nomMedecinTraitant.set(v); }

    public String getNomComplet() { return prenom.get() + " " + nom.get(); }

    @Override
    public String toString() { return getNomComplet() + " (N°" + getNumAssure() + ")"; }
}
