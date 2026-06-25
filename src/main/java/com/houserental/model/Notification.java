package com.houserental.model;

import javafx.beans.property.*;
import java.time.LocalDateTime;

/**
 * Modèle Notification — notifications internes à l'application.
 * Types : RESERVATION_CONFIRMEE | RESERVATION_ANNULEE | PAIEMENT_RECU |
 *         RAPPEL_PAIEMENT | RAPPEL_ARRIVEE | INFO
 */
public class Notification {

    public enum Type {
        RESERVATION_CONFIRMEE("✅", "#27ae60"),
        RESERVATION_ANNULEE("❌", "#e74c3c"),
        PAIEMENT_RECU("💳", "#2980b9"),
        RAPPEL_PAIEMENT("⚠️", "#f39c12"),
        RAPPEL_ARRIVEE("🏠", "#9b59b6"),
        INFO("ℹ️", "#7f8c8d");

        public final String icon;
        public final String color;
        Type(String icon, String color) { this.icon = icon; this.color = color; }
    }

    private final IntegerProperty id                  = new SimpleIntegerProperty();
    private final IntegerProperty idUtilisateur       = new SimpleIntegerProperty();
    private final StringProperty  titre               = new SimpleStringProperty();
    private final StringProperty  message             = new SimpleStringProperty();
    private final StringProperty  type                = new SimpleStringProperty("INFO");
    private final BooleanProperty lue                 = new SimpleBooleanProperty(false);
    private final ObjectProperty<LocalDateTime> dateCreation = new SimpleObjectProperty<>();

    public Notification() { this.dateCreation.set(LocalDateTime.now()); }

    public Notification(int idUtilisateur, String titre, String message, Type type) {
        this.idUtilisateur.set(idUtilisateur);
        this.titre.set(titre);
        this.message.set(message);
        this.type.set(type.name());
        this.dateCreation.set(LocalDateTime.now());
    }

    public int getId()                    { return id.get(); }
    public void setId(int v)              { id.set(v); }

    public int getIdUtilisateur()         { return idUtilisateur.get(); }
    public void setIdUtilisateur(int v)   { idUtilisateur.set(v); }

    public String getTitre()              { return titre.get(); }
    public void setTitre(String v)        { titre.set(v); }
    public StringProperty titreProperty() { return titre; }

    public String getMessage()            { return message.get(); }
    public void setMessage(String v)      { message.set(v); }
    public StringProperty messageProperty(){ return message; }

    public String getType()               { return type.get(); }
    public void setType(String v)         { type.set(v); }

    public boolean isLue()               { return lue.get(); }
    public void setLue(boolean v)        { lue.set(v); }
    public BooleanProperty lueProperty() { return lue; }

    public LocalDateTime getDateCreation()             { return dateCreation.get(); }
    public void setDateCreation(LocalDateTime v)       { dateCreation.set(v); }

    public Type getTypeEnum() {
        try { return Type.valueOf(getType()); }
        catch (Exception e) { return Type.INFO; }
    }

    public String getIcon() { return getTypeEnum().icon; }
    public String getColor() { return getTypeEnum().color; }
}
