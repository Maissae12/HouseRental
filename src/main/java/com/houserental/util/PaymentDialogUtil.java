package com.houserental.util;

import com.houserental.model.Location;
import com.houserental.model.Paiement;
import com.houserental.dao.LocationDAO;
import com.houserental.service.PaiementService;
import com.houserental.service.PdfService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public final class PaymentDialogUtil {
    private PaymentDialogUtil() {}

    public static boolean showPaymentDialog(Window owner, Location loc) {
        if (loc == null) {
            AlertUtil.showError("Paiement", "Reservation introuvable.");
            return false;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Paiement securise");
        dialog.setHeaderText("Confirmer le paiement de la reservation");
        if (owner != null) dialog.initOwner(owner);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField montantField = new TextField(String.format("%.0f", loc.getMontantRestant()));
        montantField.setEditable(false);
        TextField nomCarte = new TextField();
        TextField numeroCarte = new TextField();
        TextField expiration = new TextField();
        PasswordField cvv = new PasswordField();
        ComboBox<String> mode = new ComboBox<>();
        mode.getItems().addAll("carte", "virement", "especes");
        mode.setValue("carte");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Maison"), new Label(loc.getAdresseMaison()));
        form.addRow(1, new Label("Dates"), new Label(loc.getDateDebut() + " au " + loc.getDateFin()));
        form.addRow(2, new Label("Restant du"), new Label(String.format("%,.0f MAD", loc.getMontantRestant())));
        form.addRow(3, new Label("Montant"), montantField);
        form.addRow(4, new Label("Mode"), mode);
        form.addRow(5, new Label("Nom sur carte"), nomCarte);
        form.addRow(6, new Label("Numero carte"), numeroCarte);
        form.addRow(7, new Label("Expiration"), expiration);
        form.addRow(8, new Label("CVV"), cvv);

        VBox root = new VBox(12, form);
        root.setPadding(new Insets(12));
        dialog.getDialogPane().setContent(root);

        Node ok = dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            if (!validatePaymentForm(montantField, mode, numeroCarte, expiration, cvv)) {
                e.consume();
            }
        });

        return dialog.showAndWait()
            .filter(bt -> bt == ButtonType.OK)
            .map(bt -> processPayment(owner, loc, montantField.getText(), mode.getValue()))
            .orElse(false);
    }

    private static boolean validatePaymentForm(TextField montantField, ComboBox<String> mode,
                                               TextField numeroCarte, TextField expiration, PasswordField cvv) {
        double montant;
        try {
            montant = Double.parseDouble(montantField.getText().trim().replace(",", "."));
        } catch (Exception e) {
            AlertUtil.showWarning("Paiement", "Montant invalide.");
            return false;
        }
        if (montant <= 0) {
            AlertUtil.showWarning("Paiement", "Le montant doit etre positif.");
            return false;
        }
        if ("carte".equalsIgnoreCase(mode.getValue())) {
            if (!numeroCarte.getText().replace(" ", "").matches("\\d{12,19}")) {
                AlertUtil.showWarning("Paiement", "Numero de carte invalide.");
                return false;
            }
            if (!expiration.getText().trim().matches("\\d{2}/\\d{2}")) {
                AlertUtil.showWarning("Paiement", "Expiration attendue au format MM/AA.");
                return false;
            }
            if (!cvv.getText().trim().matches("\\d{3,4}")) {
                AlertUtil.showWarning("Paiement", "CVV invalide.");
                return false;
            }
        }
        return true;
    }

    private static boolean processPayment(Window owner, Location loc, String montantText, String mode) {
        double montant = Double.parseDouble(montantText.trim().replace(",", "."));
        PaiementService.Result result = PaiementService.getInstance().payer(loc, montant, mode);
        if (!result.success()) {
            AlertUtil.showError("Paiement refuse", result.message());
            return false;
        }
        showPaymentCard(owner, result.paiement(), generateDocuments(loc, result.paiement()));
        return true;
    }

    private static List<String> generateDocuments(Location loc, Paiement paiement) {
        List<String> paths = new ArrayList<>();
        try {
            File dir = new File("exports/paiements");
            if (!dir.exists()) dir.mkdirs();
            Location refreshed = LocationDAO.getInstance().findById(loc.getId());
            if (refreshed != null) {
                paths.add(PdfService.getInstance().genererFacture(refreshed, dir.getAbsolutePath()));
                paths.add(PdfService.getInstance().genererRecu(refreshed, paiement.getMontant(), dir.getAbsolutePath()));
            }
        } catch (Exception e) {
            paths.add("Documents PDF non générés : " + e.getMessage());
        }
        return paths;
    }

    private static void showPaymentCard(Window owner, Paiement paiement, List<String> documents) {
        Dialog<ButtonType> card = new Dialog<>();
        card.setTitle("Carte de paiement");
        card.setHeaderText("Paiement effectue");
        if (owner != null) card.initOwner(owner);
        card.getDialogPane().getButtonTypes().add(ButtonType.OK);

        VBox box = new VBox(8);
        box.setPadding(new Insets(16));
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle("-fx-background-color:white; -fx-border-color:#2c3e50; -fx-border-width:2; -fx-border-radius:8; -fx-background-radius:8;");
        box.getChildren().addAll(
            bold("HouseRental Pro - Recu de transaction"),
            row("Locataire", paiement.getNomLocataire()),
            row("Maison", paiement.getNomMaison()),
            row("Prix total", String.format("%,.0f MAD", paiement.getMontantTotal())),
            row("Montant paye", String.format("%,.0f MAD", paiement.getMontant())),
            row("Dates", paiement.getDateDebut() + " au " + paiement.getDateFin()),
            row("Transaction", paiement.getNumeroTransaction()),
            row("Date paiement", paiement.getDatePaiement()),
            row("Commission admin", String.format("%,.0f MAD", paiement.getCommissionPlateforme())),
            row("Versement proprietaire", String.format("%,.0f MAD", paiement.getMontantProprietaire()))
        );
        if (documents != null && !documents.isEmpty()) {
            box.getChildren().add(bold("Documents générés"));
            for (String path : documents) box.getChildren().add(row("PDF", path));
        }
        card.getDialogPane().setContent(box);
        card.showAndWait();
    }

    private static Label bold(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:16px; -fx-font-weight:bold; -fx-text-fill:#2c3e50;");
        return l;
    }

    private static HBox row(String label, String value) {
        Label left = new Label(label + " : ");
        left.setStyle("-fx-font-weight:bold;");
        Label right = new Label(value == null ? "" : value);
        right.setWrapText(true);
        return new HBox(6, left, right);
    }
}
