package com.securitesociale.model;

import javafx.beans.property.*;
import java.math.BigDecimal;

public class Remboursement {
    private final IntegerProperty numRemboursement = new SimpleIntegerProperty();
    private final StringProperty nature = new SimpleStringProperty();
    private final ObjectProperty<BigDecimal> taux = new SimpleObjectProperty<>();
    private final ObjectProperty<BigDecimal> montant = new SimpleObjectProperty<>();
    private final StringProperty modeReglement = new SimpleStringProperty();
    private final StringProperty statut = new SimpleStringProperty("EN_ATTENTE");
    private final IntegerProperty numFeuille = new SimpleIntegerProperty();
    private final StringProperty nomAssure = new SimpleStringProperty();

    public Remboursement() {}

    public Remboursement(int numRemboursement, String nature, BigDecimal taux, BigDecimal montant,
                         String modeReglement, String statut, int numFeuille, String nomAssure) {
        this.numRemboursement.set(numRemboursement);
        this.nature.set(nature);
        this.taux.set(taux);
        this.montant.set(montant);
        this.modeReglement.set(modeReglement);
        this.statut.set(statut);
        this.numFeuille.set(numFeuille);
        this.nomAssure.set(nomAssure);
    }

    public IntegerProperty numRemboursementProperty() { return numRemboursement; }
    public StringProperty natureProperty() { return nature; }
    public ObjectProperty<BigDecimal> tauxProperty() { return taux; }
    public ObjectProperty<BigDecimal> montantProperty() { return montant; }
    public StringProperty modeReglementProperty() { return modeReglement; }
    public StringProperty statutProperty() { return statut; }
    public IntegerProperty numFeuilleProperty() { return numFeuille; }
    public StringProperty nomAssureProperty() { return nomAssure; }

    public int getNumRemboursement() { return numRemboursement.get(); }
    public void setNumRemboursement(int v) { numRemboursement.set(v); }
    public String getNature() { return nature.get(); }
    public void setNature(String v) { nature.set(v); }
    public BigDecimal getTaux() { return taux.get(); }
    public void setTaux(BigDecimal v) { taux.set(v); }
    public BigDecimal getMontant() { return montant.get(); }
    public void setMontant(BigDecimal v) { montant.set(v); }
    public String getModeReglement() { return modeReglement.get(); }
    public void setModeReglement(String v) { modeReglement.set(v); }
    public String getStatut() { return statut.get(); }
    public void setStatut(String v) { statut.set(v); }
    public int getNumFeuille() { return numFeuille.get(); }
    public void setNumFeuille(int v) { numFeuille.set(v); }
    public String getNomAssure() { return nomAssure.get(); }
    public void setNomAssure(String v) { nomAssure.set(v); }
}
