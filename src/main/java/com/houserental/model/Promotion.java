package com.houserental.model;

import javafx.beans.property.*;

public class Promotion {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty code = new SimpleStringProperty();
    private final StringProperty description = new SimpleStringProperty();
    private final StringProperty type = new SimpleStringProperty("code");
    private final DoubleProperty pourcentage = new SimpleDoubleProperty();
    private final StringProperty dateDebut = new SimpleStringProperty();
    private final StringProperty dateFin = new SimpleStringProperty();
    private final BooleanProperty actif = new SimpleBooleanProperty(true);

    public int getId() { return id.get(); }
    public void setId(int v) { id.set(v); }
    public IntegerProperty idProperty() { return id; }

    public String getCode() { return code.get(); }
    public void setCode(String v) { code.set(v); }
    public StringProperty codeProperty() { return code; }

    public String getDescription() { return description.get(); }
    public void setDescription(String v) { description.set(v); }
    public StringProperty descriptionProperty() { return description; }

    public String getType() { return type.get(); }
    public void setType(String v) { type.set(v); }
    public StringProperty typeProperty() { return type; }

    public double getPourcentage() { return pourcentage.get(); }
    public void setPourcentage(double v) { pourcentage.set(v); }
    public DoubleProperty pourcentageProperty() { return pourcentage; }

    public String getDateDebut() { return dateDebut.get(); }
    public void setDateDebut(String v) { dateDebut.set(v); }
    public StringProperty dateDebutProperty() { return dateDebut; }

    public String getDateFin() { return dateFin.get(); }
    public void setDateFin(String v) { dateFin.set(v); }
    public StringProperty dateFinProperty() { return dateFin; }

    public boolean isActif() { return actif.get(); }
    public void setActif(boolean v) { actif.set(v); }
    public BooleanProperty actifProperty() { return actif; }

    public String getStatut() { return isActif() ? "actif" : "inactif"; }
}
