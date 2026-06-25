package com.houserental.model;

import javafx.beans.property.*;

public class RevenuProprietaire {
    private final IntegerProperty idProprietaire = new SimpleIntegerProperty();
    private final StringProperty nomProprietaire = new SimpleStringProperty();
    private final IntegerProperty nbPaiements = new SimpleIntegerProperty();
    private final DoubleProperty revenuBrut = new SimpleDoubleProperty();
    private final DoubleProperty commission = new SimpleDoubleProperty();
    private final DoubleProperty revenuNet = new SimpleDoubleProperty();

    public int getIdProprietaire() { return idProprietaire.get(); }
    public void setIdProprietaire(int v) { idProprietaire.set(v); }

    public String getNomProprietaire() { return nomProprietaire.get(); }
    public void setNomProprietaire(String v) { nomProprietaire.set(v); }
    public StringProperty nomProprietaireProperty() { return nomProprietaire; }

    public int getNbPaiements() { return nbPaiements.get(); }
    public void setNbPaiements(int v) { nbPaiements.set(v); }
    public IntegerProperty nbPaiementsProperty() { return nbPaiements; }

    public double getRevenuBrut() { return revenuBrut.get(); }
    public void setRevenuBrut(double v) { revenuBrut.set(v); }
    public DoubleProperty revenuBrutProperty() { return revenuBrut; }

    public double getCommission() { return commission.get(); }
    public void setCommission(double v) { commission.set(v); }
    public DoubleProperty commissionProperty() { return commission; }

    public double getRevenuNet() { return revenuNet.get(); }
    public void setRevenuNet(double v) { revenuNet.set(v); }
    public DoubleProperty revenuNetProperty() { return revenuNet; }
}
