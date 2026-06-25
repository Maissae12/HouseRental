package com.houserental.controller;

import com.houserental.model.Location;
import com.houserental.service.ReservationService;
import com.houserental.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * ModifierReservationController — dialogue de modification de dates.
 */
public class ModifierReservationController {

    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;
    @FXML private Label      lblMontant;
    @FXML private Label      lblMaison;

    private Location location;
    private final ReservationService service = ReservationService.getInstance();

    @FXML
    public void initialize() {
        dateDebut.setOnAction(e -> updateMontant());
        dateFin.setOnAction(e -> updateMontant());
    }

    public void setLocation(Location loc) {
        this.location = loc;
        dateDebut.setValue(loc.getDateDebut());
        dateFin.setValue(loc.getDateFin());
        if (lblMaison != null) lblMaison.setText("📍 " + loc.getAdresseMaison());
        updateMontant();
    }

    private void updateMontant() {
        if (dateDebut.getValue() == null || dateFin.getValue() == null || location == null) return;
        LocalDate debut = dateDebut.getValue();
        LocalDate fin   = dateFin.getValue();
        if (fin.isAfter(debut)) {
            long jours = ChronoUnit.DAYS.between(debut, fin);
            double montant = service.calculerMontant(
                location.getMontant() / (location.getNbJours() / 30.0 == 0 ? 1 : location.getNbJours() / 30.0),
                debut, fin);
            lblMontant.setText(String.format("💰 Nouveau montant estimé : %,.0f MAD (%d jours)", montant, jours));
            lblMontant.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        } else {
            lblMontant.setText("⚠️ Date de fin invalide.");
            lblMontant.setStyle("-fx-text-fill: #e74c3c;");
        }
    }

    @FXML
    private void handleSave() {
        ReservationService.Result result = service.modifierReservation(
            location, dateDebut.getValue(), dateFin.getValue());
        if (result.isSuccess()) {
            AlertUtil.showInfo("Modification effectuée ✅", result.getMessage());
            closeDialog();
        } else {
            AlertUtil.showError("Erreur", result.getMessage());
        }
    }

    @FXML private void handleCancel() { closeDialog(); }
    private void closeDialog() { ((Stage) lblMaison.getScene().getWindow()).close(); }
}
