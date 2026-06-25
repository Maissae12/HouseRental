package com.houserental;

import com.houserental.util.DatabaseManager;
import com.houserental.util.SessionManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * MainApp — point d'entrée de HouseRental Pro v2.0.
 *
 * NOTE : Si vous avez une erreur "start(Stage) does not override",
 * vérifiez que javafx.graphics est bien dans le module-path Maven.
 * La commande : mvn javafx:run  gère cela automatiquement.
 */
public class MainApp extends Application {

    private static Stage  primaryStage;
    private static boolean darkMode = false;

    /**
     * Point d'entrée JavaFX. Appelé automatiquement par Application.launch().
     */
    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        DatabaseManager.getInstance().initializeDatabase();
        loadLoginScreen();

        stage.setTitle("🏠 HouseRental Pro — Gestion & Réservation");
        stage.setMinWidth(1000);
        stage.setMinHeight(680);
        stage.show();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Navigation
    // ─────────────────────────────────────────────────────────────────────────

    public static void loadLoginScreen() throws IOException {
        loadScene("/com/houserental/fxml/Login.fxml", 1100, 700);
        primaryStage.setTitle("🏠 HouseRental Pro");
    }

    public static void loadAdminDashboard() throws IOException {
        loadScene("/com/houserental/fxml/AdminDashboard.fxml", 1280, 800);
        primaryStage.setTitle("🏠 HouseRental Pro — Espace Admin");
    }

    public static void loadUserDashboard() throws IOException {
        loadScene("/com/houserental/fxml/UserDashboard.fxml", 1280, 800);
        primaryStage.setTitle("🏠 HouseRental Pro — Trouvez votre maison");
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────────────────────────────────

    private static void loadScene(String fxmlPath, double w, double h) throws IOException {
        URL fxml = MainApp.class.getResource(fxmlPath);
        if (fxml == null) throw new IOException("FXML introuvable : " + fxmlPath);
        FXMLLoader loader = new FXMLLoader(fxml);
        Scene scene = new Scene(loader.load(), w, h);
        applyTheme(scene);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    /** Applique la feuille de style selon le thème actif. */
    public static void applyTheme(Scene scene) {
        scene.getStylesheets().clear();
        URL css = MainApp.class.getResource("/com/houserental/css/styles.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
        if (darkMode) {
            URL dark = MainApp.class.getResource("/com/houserental/css/dark.css");
            if (dark != null) scene.getStylesheets().add(dark.toExternalForm());
        }
    }

    public static void toggleDarkMode() {
        darkMode = !darkMode;
        if (primaryStage.getScene() != null) {
            applyTheme(primaryStage.getScene());
        }
    }

    public static boolean isDarkMode()     { return darkMode; }
    public static Stage  getPrimaryStage() { return primaryStage; }

    /**
     * Launcher séparé — obligatoire pour les fat-JAR sans JavaFX natif.
     * Utilise un main() dans une classe non-Application pour éviter
     * l'erreur "JavaFX runtime components are missing".
     */
    public static void main(String[] args) {
        launch(args);
    }
}
