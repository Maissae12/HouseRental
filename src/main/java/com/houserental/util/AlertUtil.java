package com.houserental.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

/**
 * AlertUtil — boîtes de dialogue stylisées.
 */
public class AlertUtil {

    private static void style(Alert alert) {
        try {
            alert.getDialogPane().getStylesheets().add(
                AlertUtil.class.getResource("/com/houserental/css/styles.css").toExternalForm()
            );
        } catch (Exception ignored) {}
    }

    public static void showInfo(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(message);
        style(a); a.showAndWait();
    }

    public static void showError(String title, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(message);
        style(a); a.showAndWait();
    }

    public static void showWarning(String title, String message) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(message);
        style(a); a.showAndWait();
    }

    public static boolean showConfirm(String title, String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(message);
        style(a);
        Optional<ButtonType> result = a.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    public static Optional<String> showTextInput(String title, String prompt, String defaultVal) {
        TextInputDialog d = new TextInputDialog(defaultVal != null ? defaultVal : "");
        d.setTitle(title); d.setHeaderText(null); d.setContentText(prompt);
        try {
            d.getDialogPane().getStylesheets().add(
                AlertUtil.class.getResource("/com/houserental/css/styles.css").toExternalForm()
            );
        } catch (Exception ignored) {}
        return d.showAndWait();
    }
}
