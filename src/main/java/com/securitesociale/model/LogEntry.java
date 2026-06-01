package com.securitesociale.model;

import javafx.beans.property.*;
import java.time.LocalDateTime;

public class LogEntry {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty utilisateur = new SimpleStringProperty();
    private final StringProperty action = new SimpleStringProperty();
    private final StringProperty details = new SimpleStringProperty();
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>();

    public LogEntry() {}

    public LogEntry(int id, String utilisateur, String action, String details, LocalDateTime createdAt) {
        this.id.set(id);
        this.utilisateur.set(utilisateur);
        this.action.set(action);
        this.details.set(details);
        this.createdAt.set(createdAt);
    }

    public IntegerProperty idProperty() { return id; }
    public StringProperty utilisateurProperty() { return utilisateur; }
    public StringProperty actionProperty() { return action; }
    public StringProperty detailsProperty() { return details; }
    public ObjectProperty<LocalDateTime> createdAtProperty() { return createdAt; }

    public int getId() { return id.get(); }
    public String getUtilisateur() { return utilisateur.get(); }
    public String getAction() { return action.get(); }
    public String getDetails() { return details.get(); }
    public LocalDateTime getCreatedAt() { return createdAt.get(); }
}
