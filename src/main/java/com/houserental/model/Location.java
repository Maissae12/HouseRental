package com.houserental.model;

import javafx.beans.property.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Modèle Location (Réservation) — version Pro.
 * Inclut : statut, pénalités d'annulation, paiement partiel, timestamps.
 */
public class Location {

    // ─── Identité ────────────────────────────────────────────────────────────
    private final IntegerProperty id               = new SimpleIntegerProperty();
    private final IntegerProperty idMaison         = new SimpleIntegerProperty();
    private final IntegerProperty idUtilisateur    = new SimpleIntegerProperty();

    // ─── Dates ───────────────────────────────────────────────────────────────
    private final ObjectProperty<LocalDate> dateDebut     = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> dateFin       = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDateTime> dateReservation = new SimpleObjectProperty<>();

    // ─── Finances ────────────────────────────────────────────────────────────
    private final DoubleProperty  montant          = new SimpleDoubleProperty();
    private final DoubleProperty  montantPaye      = new SimpleDoubleProperty();
    private final DoubleProperty  penalite         = new SimpleDoubleProperty();
    private final DoubleProperty  reduction        = new SimpleDoubleProperty();
    private final StringProperty  codePromo        = new SimpleStringProperty();

    // ─── Statuts ─────────────────────────────────────────────────────────────
    /** confirmée | annulée | en_attente | terminée */
    private final StringProperty  statut           = new SimpleStringProperty("confirmée");
    /** payé | en_attente | partiel | remboursé | échoué */
    private final StringProperty  statutPaiement   = new SimpleStringProperty("en_attente");

    // ─── Champs joints pour l'affichage ──────────────────────────────────────
    private final StringProperty  adresseMaison    = new SimpleStringProperty();
    private final StringProperty  nomUtilisateur   = new SimpleStringProperty();
    private final StringProperty  villeMaison      = new SimpleStringProperty();

    // ─────────────────────────────────────────────────────────────────────────
    // Constructeurs
    // ─────────────────────────────────────────────────────────────────────────

    public Location() {}

    public Location(int id, int idMaison, int idUtilisateur,
                    LocalDate dateDebut, LocalDate dateFin, double montant) {
        this.id.set(id);
        this.idMaison.set(idMaison);
        this.idUtilisateur.set(idUtilisateur);
        this.dateDebut.set(dateDebut);
        this.dateFin.set(dateFin);
        this.montant.set(montant);
        this.dateReservation.set(LocalDateTime.now());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Getters / Setters / Properties
    // ─────────────────────────────────────────────────────────────────────────

    public int getId()                          { return id.get(); }
    public void setId(int v)                    { id.set(v); }
    public IntegerProperty idProperty()         { return id; }

    public int getIdMaison()                    { return idMaison.get(); }
    public void setIdMaison(int v)              { idMaison.set(v); }
    public IntegerProperty idMaisonProperty()   { return idMaison; }

    public int getIdUtilisateur()               { return idUtilisateur.get(); }
    public void setIdUtilisateur(int v)         { idUtilisateur.set(v); }
    public IntegerProperty idUtilisateurProperty(){ return idUtilisateur; }

    public LocalDate getDateDebut()             { return dateDebut.get(); }
    public void setDateDebut(LocalDate v)       { dateDebut.set(v); }
    public ObjectProperty<LocalDate> dateDebutProperty(){ return dateDebut; }

    public LocalDate getDateFin()               { return dateFin.get(); }
    public void setDateFin(LocalDate v)         { dateFin.set(v); }
    public ObjectProperty<LocalDate> dateFinProperty(){ return dateFin; }

    public LocalDateTime getDateReservation()   { return dateReservation.get(); }
    public void setDateReservation(LocalDateTime v){ dateReservation.set(v); }
    public ObjectProperty<LocalDateTime> dateReservationProperty(){ return dateReservation; }

    public double getMontant()                  { return montant.get(); }
    public void setMontant(double v)            { montant.set(v); }
    public DoubleProperty montantProperty()     { return montant; }

    public double getMontantPaye()              { return montantPaye.get(); }
    public void setMontantPaye(double v)        { montantPaye.set(v); }
    public DoubleProperty montantPayeProperty() { return montantPaye; }

    public double getPenalite()                 { return penalite.get(); }
    public void setPenalite(double v)           { penalite.set(v); }
    public DoubleProperty penaliteProperty()    { return penalite; }

    public double getReduction()                { return reduction.get(); }
    public void setReduction(double v)          { reduction.set(v); }
    public DoubleProperty reductionProperty()   { return reduction; }

    public String getCodePromo()                { return codePromo.get(); }
    public void setCodePromo(String v)          { codePromo.set(v); }
    public StringProperty codePromoProperty()   { return codePromo; }

    public String getStatut()                   { return statut.get(); }
    public void setStatut(String v)             { statut.set(v); }
    public StringProperty statutProperty()      { return statut; }

    public String getStatutPaiement()           { return statutPaiement.get(); }
    public void setStatutPaiement(String v)     { statutPaiement.set(v); }
    public StringProperty statutPaiementProperty(){ return statutPaiement; }

    public String getAdresseMaison()            { return adresseMaison.get(); }
    public void setAdresseMaison(String v)      { adresseMaison.set(v); }
    public StringProperty adresseMaisonProperty(){ return adresseMaison; }

    public String getNomUtilisateur()           { return nomUtilisateur.get(); }
    public void setNomUtilisateur(String v)     { nomUtilisateur.set(v); }
    public StringProperty nomUtilisateurProperty(){ return nomUtilisateur; }

    public String getVilleMaison()              { return villeMaison.get(); }
    public void setVilleMaison(String v)        { villeMaison.set(v); }
    public StringProperty villeMaisonProperty() { return villeMaison; }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    /** Nombre de jours de la réservation. */
    public long getNbJours() {
        if (dateDebut.get() != null && dateFin.get() != null)
            return ChronoUnit.DAYS.between(dateDebut.get(), dateFin.get());
        return 0;
    }

    /** Montant restant à payer. */
    public double getMontantRestant() {
        return Math.max(0, getMontant() + getPenalite() - getMontantPaye());
    }

    /** Vérifie si la réservation est annulable (statut = confirmée). */
    public boolean isAnnulable() {
        return "confirmée".equalsIgnoreCase(getStatut()) || "en_attente".equalsIgnoreCase(getStatut());
    }

    /**
     * Calcule la pénalité d'annulation selon la politique :
     * < 24h  → 100% du montant
     * 1-3 j  → 50%
     * 3-7 j  → 20%
     * > 7 j  → 0%
     */
    public double calculerPenaliteAnnulation() {
        if (dateDebut.get() == null) return 0;
        long joursRestants = ChronoUnit.DAYS.between(LocalDate.now(), dateDebut.get());
        double m = getMontant();
        if (joursRestants < 1)  return m * 1.00;
        if (joursRestants <= 3) return m * 0.50;
        if (joursRestants <= 7) return m * 0.20;
        return 0;
    }
}
