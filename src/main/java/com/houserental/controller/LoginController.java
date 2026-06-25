package com.houserental.controller;

import com.houserental.MainApp;
import com.houserental.dao.UtilisateurDAO;
import com.houserental.model.Utilisateur;
import com.houserental.util.AlertUtil;
import com.houserental.util.SessionManager;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * LoginController — connexion et inscription avec animations.
 */
public class LoginController {

    @FXML private TabPane   tabPane;
    @FXML private TextField loginEmail;
    @FXML private PasswordField loginPassword;
    @FXML private Button    btnLogin;
    @FXML private Label     statusLabel;

    @FXML private TextField     regNom;
    @FXML private TextField     regPrenom;
    @FXML private TextField     regEmail;
    @FXML private PasswordField regPassword;
    @FXML private PasswordField regPasswordConfirm;
    @FXML private TextField     regTelephone;
    @FXML private ComboBox<String> regRole;

    @FXML private VBox loginCard;

    private final UtilisateurDAO dao = UtilisateurDAO.getInstance();

    @FXML
    public void initialize() {
        // Raccourcis clavier
        loginPassword.setOnAction(e -> handleLogin());
        if (regPasswordConfirm != null) regPasswordConfirm.setOnAction(e -> handleRegister());

        // Rôles disponibles à l'inscription
        if (regRole != null) {
            regRole.getItems().addAll("locataire", "proprietaire");
            regRole.setValue("locataire");
        }

        // Animation d'entrée
        if (loginCard != null) {
            loginCard.setOpacity(0);
            FadeTransition ft = new FadeTransition(Duration.millis(600), loginCard);
            ft.setFromValue(0); ft.setToValue(1); ft.play();
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Connexion
    // ─────────────────────────────────────────────────────────────────────────

    @FXML
    private void handleLogin() {
        String email    = loginEmail.getText().trim();
        String password = loginPassword.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showStatus("Veuillez remplir tous les champs.", true); return;
        }

        Utilisateur user = dao.findByEmailAndPassword(email, password);
        if (user != null) {
            SessionManager.getInstance().setCurrentUser(user);
            try {
                if (user.isAdmin()) {
                    // Admin → espace admin complet
                    MainApp.loadAdminDashboard();
                } else {
                    // Locataire ET Propriétaire → même espace unifié
                    // L'onglet "Mes maisons" s'affiche automatiquement pour le propriétaire
                    MainApp.loadUserDashboard();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                AlertUtil.showError("Erreur", "Impossible de charger l'interface : " + ex.getMessage());
            }
        } else {
            showStatus("Email ou mot de passe incorrect.", true);
            loginPassword.clear();
            // Animation de shake
            if (loginCard != null) shakeAnimation(loginCard);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Inscription
    // ─────────────────────────────────────────────────────────────────────────

    @FXML
    private void handleRegister() {
        String nom     = regNom.getText().trim();
        String prenom  = regPrenom.getText().trim();
        String email   = regEmail.getText().trim();
        String pwd     = regPassword.getText();
        String confirm = regPasswordConfirm.getText();
        String tel     = regTelephone != null ? regTelephone.getText().trim() : "";
        String role    = regRole != null ? regRole.getValue() : "locataire";

        // Validations
        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || pwd.isEmpty()) {
            showStatus("Veuillez remplir tous les champs obligatoires.", true); return;
        }
        if (!email.matches("^[\\w.+\\-]+@[\\w\\-]+\\.[a-zA-Z]{2,}$")) {
            showStatus("Adresse email invalide.", true); return;
        }
        if (!pwd.equals(confirm)) {
            showStatus("Les mots de passe ne correspondent pas.", true); return;
        }
        if (pwd.length() < 6) {
            showStatus("Le mot de passe doit avoir au moins 6 caractères.", true); return;
        }
        if (dao.emailExists(email)) {
            showStatus("Cet email est déjà utilisé.", true); return;
        }

        Utilisateur newUser = new Utilisateur();
        newUser.setNom(nom);
        newUser.setPrenom(prenom);
        newUser.setEmail(email);
        newUser.setMotDePasse(pwd);
        newUser.setRole(role);
        newUser.setTelephone(tel);

        if (dao.insert(newUser)) {
            showStatus("✅ Compte créé avec succès ! Connectez-vous.", false);
            clearRegisterForm();
            tabPane.getSelectionModel().select(0);
            loginEmail.setText(email);
        } else {
            showStatus("Erreur lors de la création du compte.", true);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────────────────────────────────

    private void showStatus(String msg, boolean isError) {
        statusLabel.setText(msg);
        statusLabel.getStyleClass().removeAll("status-error", "status-success");
        statusLabel.getStyleClass().add(isError ? "status-error" : "status-success");
        statusLabel.setVisible(true);
    }

    private void clearRegisterForm() {
        regNom.clear(); regPrenom.clear(); regEmail.clear();
        regPassword.clear(); regPasswordConfirm.clear();
        if (regTelephone != null) regTelephone.clear();
    }

    private void shakeAnimation(javafx.scene.Node node) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(60), node);
        tt.setByX(10);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.setOnFinished(e -> node.setTranslateX(0));
        tt.play();
    }
}
