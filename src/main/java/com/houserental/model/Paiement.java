package com.houserental.model;

import javafx.beans.property.*;

public class Paiement {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final IntegerProperty idLocation = new SimpleIntegerProperty();
    private final IntegerProperty idLocataire = new SimpleIntegerProperty();
    private final IntegerProperty idProprietaire = new SimpleIntegerProperty();
    private final IntegerProperty idMaison = new SimpleIntegerProperty();
    private final StringProperty numeroTransaction = new SimpleStringProperty();
    private final StringProperty nomLocataire = new SimpleStringProperty();
    private final StringProperty nomMaison = new SimpleStringProperty();
    private final StringProperty mode = new SimpleStringProperty("carte");
    private final StringProperty statut = new SimpleStringProperty("paye");
    private final StringProperty datePaiement = new SimpleStringProperty();
    private final StringProperty dateDebut = new SimpleStringProperty();
    private final StringProperty dateFin = new SimpleStringProperty();
    private final StringProperty codePromo = new SimpleStringProperty();
    private final DoubleProperty montant = new SimpleDoubleProperty();
    private final DoubleProperty montantTotal = new SimpleDoubleProperty();
    private final DoubleProperty commissionPlateforme = new SimpleDoubleProperty();
    private final DoubleProperty montantProprietaire = new SimpleDoubleProperty();
    private final DoubleProperty tauxCommission = new SimpleDoubleProperty();
    private final DoubleProperty reduction = new SimpleDoubleProperty();

    public int getId() { return id.get(); }
    public void setId(int v) { id.set(v); }
    public IntegerProperty idProperty() { return id; }

    public int getIdLocation() { return idLocation.get(); }
    public void setIdLocation(int v) { idLocation.set(v); }
    public IntegerProperty idLocationProperty() { return idLocation; }

    public int getIdLocataire() { return idLocataire.get(); }
    public void setIdLocataire(int v) { idLocataire.set(v); }

    public int getIdProprietaire() { return idProprietaire.get(); }
    public void setIdProprietaire(int v) { idProprietaire.set(v); }

    public int getIdMaison() { return idMaison.get(); }
    public void setIdMaison(int v) { idMaison.set(v); }

    public String getNumeroTransaction() { return numeroTransaction.get(); }
    public void setNumeroTransaction(String v) { numeroTransaction.set(v); }
    public StringProperty numeroTransactionProperty() { return numeroTransaction; }

    public String getNomLocataire() { return nomLocataire.get(); }
    public void setNomLocataire(String v) { nomLocataire.set(v); }
    public StringProperty nomLocataireProperty() { return nomLocataire; }

    public String getNomMaison() { return nomMaison.get(); }
    public void setNomMaison(String v) { nomMaison.set(v); }
    public StringProperty nomMaisonProperty() { return nomMaison; }

    public String getMode() { return mode.get(); }
    public void setMode(String v) { mode.set(v); }
    public StringProperty modeProperty() { return mode; }

    public String getStatut() { return statut.get(); }
    public void setStatut(String v) { statut.set(v); }
    public StringProperty statutProperty() { return statut; }

    public String getDatePaiement() { return datePaiement.get(); }
    public void setDatePaiement(String v) { datePaiement.set(v); }
    public StringProperty datePaiementProperty() { return datePaiement; }

    public String getDateDebut() { return dateDebut.get(); }
    public void setDateDebut(String v) { dateDebut.set(v); }

    public String getDateFin() { return dateFin.get(); }
    public void setDateFin(String v) { dateFin.set(v); }

    public String getCodePromo() { return codePromo.get(); }
    public void setCodePromo(String v) { codePromo.set(v); }
    public StringProperty codePromoProperty() { return codePromo; }

    public double getMontant() { return montant.get(); }
    public void setMontant(double v) { montant.set(v); }
    public DoubleProperty montantProperty() { return montant; }

    public double getMontantTotal() { return montantTotal.get(); }
    public void setMontantTotal(double v) { montantTotal.set(v); }
    public DoubleProperty montantTotalProperty() { return montantTotal; }

    public double getCommissionPlateforme() { return commissionPlateforme.get(); }
    public void setCommissionPlateforme(double v) { commissionPlateforme.set(v); }
    public DoubleProperty commissionPlateformeProperty() { return commissionPlateforme; }

    public double getMontantProprietaire() { return montantProprietaire.get(); }
    public void setMontantProprietaire(double v) { montantProprietaire.set(v); }
    public DoubleProperty montantProprietaireProperty() { return montantProprietaire; }

    public double getTauxCommission() { return tauxCommission.get(); }
    public void setTauxCommission(double v) { tauxCommission.set(v); }
    public DoubleProperty tauxCommissionProperty() { return tauxCommission; }

    public double getReduction() { return reduction.get(); }
    public void setReduction(double v) { reduction.set(v); }
    public DoubleProperty reductionProperty() { return reduction; }
}
