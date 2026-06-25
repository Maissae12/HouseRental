package com.houserental.model;

import javafx.beans.property.*;

public class TarifSaisonnier {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty saison = new SimpleStringProperty();
    private final StringProperty zoneCible = new SimpleStringProperty();
    private final DoubleProperty pourcentage = new SimpleDoubleProperty();
    private final BooleanProperty actif = new SimpleBooleanProperty(true);

    public TarifSaisonnier() {}

    public TarifSaisonnier(String saison, String zoneCible, double pourcentage, boolean actif) {
        setSaison(saison);
        setZoneCible(zoneCible);
        setPourcentage(pourcentage);
        setActif(actif);
    }

    public int getId() { return id.get(); }
    public void setId(int v) { id.set(v); }
    public IntegerProperty idProperty() { return id; }

    public String getSaison() { return saison.get(); }
    public void setSaison(String v) { saison.set(v); }
    public StringProperty saisonProperty() { return saison; }

    public String getZoneCible() { return zoneCible.get(); }
    public void setZoneCible(String v) { zoneCible.set(v); }
    public StringProperty zoneCibleProperty() { return zoneCible; }

    public double getPourcentage() { return pourcentage.get(); }
    public void setPourcentage(double v) { pourcentage.set(v); }
    public DoubleProperty pourcentageProperty() { return pourcentage; }

    public boolean isActif() { return actif.get(); }
    public void setActif(boolean v) { actif.set(v); }
    public BooleanProperty actifProperty() { return actif; }
}
