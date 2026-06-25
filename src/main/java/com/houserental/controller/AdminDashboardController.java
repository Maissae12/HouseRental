package com.houserental.controller;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import com.houserental.MainApp;
import com.houserental.dao.AvisDAO;
import com.houserental.dao.LocationDAO;
import com.houserental.dao.MaisonDAO;
import com.houserental.dao.PaiementDAO;
import com.houserental.dao.ParametreDAO;
import com.houserental.dao.PromotionDAO;
import com.houserental.dao.TarifSaisonnierDAO;
import com.houserental.dao.UtilisateurDAO;
import com.houserental.model.Avis;
import com.houserental.model.Location;
import com.houserental.model.Maison;
import com.houserental.model.Paiement;
import com.houserental.model.Promotion;
import com.houserental.model.RevenuProprietaire;
import com.houserental.model.Utilisateur;
import com.houserental.service.ExcelService;
import com.houserental.service.PdfService;
import com.houserental.util.AlertUtil;
import com.houserental.util.SessionManager;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * AdminDashboardController — espace administrateur complet.
 *
 * Onglets :
 *  - Dashboard (KPIs + graphiques revenus)
 *  - Maisons (CRUD + filtres + export)
 *  - Réservations (validation, annulation, paiement)
 *  - Utilisateurs (gestion des comptes)
 *  - Avis (modération)
 */
public class AdminDashboardController {

    // ─── Topbar ──────────────────────────────────────────────────────────────
    @FXML private Label lblAdminName;

    // ─── KPIs ────────────────────────────────────────────────────────────────
    @FXML private Label lblTotalMaisons;
    @FXML private Label lblDisponibles;
    @FXML private Label lblOccupees;
    @FXML private Label lblTotalLocations;
    @FXML private Label lblTotalRevenus;
    @FXML private Label lblTotalUsers;

    // ─── Graphiques ──────────────────────────────────────────────────────────
    @FXML private BarChart<String, Number>  chartRevenus;
    @FXML private PieChart                  chartStatuts;

    // ─── Maisons ─────────────────────────────────────────────────────────────
    @FXML private TableView<Maison>               tableMaisons;
    @FXML private TableColumn<Maison, Integer>    colId;
    @FXML private TableColumn<Maison, String>     colAdresse;
    @FXML private TableColumn<Maison, String>     colVille;
    @FXML private TableColumn<Maison, Double>     colPrix;
    @FXML private TableColumn<Maison, String>     colStatut;
    @FXML private TableColumn<Maison, Integer>    colChambres;
    @FXML private TableColumn<Maison, Double>     colNote;
    @FXML private TableColumn<Maison, Void>       colActions;

    @FXML private TextField    filterAdresse;
    @FXML private ComboBox<String> filterStatut;
    @FXML private TextField    filterPrixMin;
    @FXML private TextField    filterPrixMax;

    // ─── Réservations ────────────────────────────────────────────────────────
    @FXML private TableView<Location>             tableLocations;
    @FXML private TableColumn<Location, String>   colLocMaison;
    @FXML private TableColumn<Location, String>   colLocUser;
    @FXML private TableColumn<Location, String>   colLocDebut;
    @FXML private TableColumn<Location, String>   colLocFin;
    @FXML private TableColumn<Location, Double>   colLocMontant;
    @FXML private TableColumn<Location, String>   colLocStatut;
    @FXML private TableColumn<Location, String>   colLocPaiement;
    @FXML private TableColumn<Location, Void>     colLocActions;

    // ─── Utilisateurs ────────────────────────────────────────────────────────
    @FXML private TableView<Utilisateur>          tableUsers;
    @FXML private TableColumn<Utilisateur, Integer> colUserId;
    @FXML private TableColumn<Utilisateur, String>  colUserNom;
    @FXML private TableColumn<Utilisateur, String>  colUserEmail;
    @FXML private TableColumn<Utilisateur, String>  colUserRole;
    @FXML private TableColumn<Utilisateur, String>  colUserStatut;
    @FXML private TableColumn<Utilisateur, Void>    colUserActions;

    // ─── Avis ────────────────────────────────────────────────────────────────
    @FXML private TableView<Avis>                 tableAvis;
    @FXML private TableColumn<Avis, String>       colAvisMaison;
    @FXML private TableColumn<Avis, String>       colAvisUser;
    @FXML private TableColumn<Avis, String>       colAvisNote;
    @FXML private TableColumn<Avis, String>       colAvisCommentaire;
    @FXML private TableColumn<Avis, String>       colAvisDate;
    @FXML private TableColumn<Avis, Void>         colAvisActions;

    @FXML private TextField fieldCommission;
    @FXML private TextField fieldTarifEte;
    @FXML private TextField fieldTarifHiver;
    @FXML private TextField fieldTarifBasse;
    @FXML private TextField fieldPromoCode;
    @FXML private TextField fieldPromoDesc;
    @FXML private TextField fieldPromoPct;
    @FXML private TableView<Paiement> tablePaiements;
    @FXML private TableColumn<Paiement, String> colPayTx;
    @FXML private TableColumn<Paiement, String> colPayLocataire;
    @FXML private TableColumn<Paiement, String> colPayMaison;
    @FXML private TableColumn<Paiement, Double> colPayMontant;
    @FXML private TableColumn<Paiement, Double> colPayCommission;
    @FXML private TableColumn<Paiement, String> colPayDate;
    @FXML private TableView<RevenuProprietaire> tableRevenus;
    @FXML private TableColumn<RevenuProprietaire, String> colRevProprio;
    @FXML private TableColumn<RevenuProprietaire, Integer> colRevNb;
    @FXML private TableColumn<RevenuProprietaire, Double> colRevBrut;
    @FXML private TableColumn<RevenuProprietaire, Double> colRevCommission;
    @FXML private TableColumn<RevenuProprietaire, Double> colRevNet;

    // ─── DAO ─────────────────────────────────────────────────────────────────
    private final MaisonDAO      maisonDAO   = MaisonDAO.getInstance();
    private final LocationDAO    locationDAO = LocationDAO.getInstance();
    private final UtilisateurDAO userDAO     = UtilisateurDAO.getInstance();
    private final AvisDAO        avisDAO     = AvisDAO.getInstance();
    private final PaiementDAO    paiementDAO = PaiementDAO.getInstance();
    private final ParametreDAO   parametreDAO = ParametreDAO.getInstance();
    private final TarifSaisonnierDAO tarifDAO = TarifSaisonnierDAO.getInstance();
    private final PromotionDAO   promotionDAO = PromotionDAO.getInstance();

    private final ObservableList<Maison>      maisonList   = FXCollections.observableArrayList();
    private final ObservableList<Location>    locationList = FXCollections.observableArrayList();
    private final ObservableList<Utilisateur> userList     = FXCollections.observableArrayList();
    private final ObservableList<Avis>        avisList     = FXCollections.observableArrayList();
    private final ObservableList<Paiement>    paiementList = FXCollections.observableArrayList();
    private final ObservableList<RevenuProprietaire> revenuList = FXCollections.observableArrayList();

    // ─────────────────────────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        if (SessionManager.getInstance().getCurrentUser() != null)
            lblAdminName.setText("👤 " + SessionManager.getInstance().getCurrentUser().getNomComplet());

        setupMaisonsTable();
        setupLocationsTable();
        setupUsersTable();
        setupAvisTable();
        setupFinanceTables();
        setupFilters();
        refreshAll();
    }

    private void refreshAll() {
        loadMaisons();
        loadLocations();
        loadUsers();
        loadAvis();
        updateKPIs();
        buildCharts();
        loadFinance();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  KPIs & Graphiques
    // ─────────────────────────────────────────────────────────────────────────

    private void updateKPIs() {
        List<Maison> allMaisons = maisonDAO.findAll();
        long dispo = allMaisons.stream().filter(Maison::isDisponible).count();
        long occ   = allMaisons.stream().filter(m -> "occupée".equalsIgnoreCase(m.getStatut())).count();
        List<Location> allLoc = locationDAO.findAll();
        double revenus = locationDAO.getTotalRevenus();

        if (lblTotalMaisons  != null) lblTotalMaisons.setText(String.valueOf(allMaisons.size()));
        if (lblDisponibles   != null) lblDisponibles.setText(String.valueOf(dispo));
        if (lblOccupees      != null) lblOccupees.setText(String.valueOf(occ));
        if (lblTotalLocations!= null) lblTotalLocations.setText(String.valueOf(allLoc.size()));
        if (lblTotalRevenus  != null) lblTotalRevenus.setText(String.format("%,.0f MAD", revenus));
        if (lblTotalUsers    != null) lblTotalUsers.setText(String.valueOf(userDAO.findAll().size()));
    }

    private void buildCharts() {
        buildRevenusChart();
        buildStatutsChart();
    }

    private void buildRevenusChart() {
        if (chartRevenus == null) return;
        chartRevenus.getData().clear();
        chartRevenus.setTitle("Revenus par mois (12 derniers mois)");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenus (MAD)");

        String[] mois = {"Jan","Fév","Mar","Avr","Mai","Jun","Jul","Aoû","Sep","Oct","Nov","Déc"};
        int currentYear = LocalDate.now().getYear();
        for (int m = 1; m <= 12; m++) {
            double rev = locationDAO.getRevenusMois(currentYear, m);
            series.getData().add(new XYChart.Data<>(mois[m - 1], rev));
        }
        chartRevenus.getData().add(series);
        chartRevenus.setLegendVisible(false);
        chartRevenus.setAnimated(true);
    }

    private void buildStatutsChart() {
        if (chartStatuts == null) return;
        chartStatuts.getData().clear();
        List<Maison> all = maisonDAO.findAll();
        long dispo = all.stream().filter(m -> "disponible".equalsIgnoreCase(m.getStatut())).count();
        long occ   = all.stream().filter(m -> "occupée".equalsIgnoreCase(m.getStatut())).count();
        long maint = all.stream().filter(m -> "maintenance".equalsIgnoreCase(m.getStatut())).count();

        if (dispo > 0) chartStatuts.getData().add(new PieChart.Data("Disponibles (" + dispo + ")", dispo));
        if (occ   > 0) chartStatuts.getData().add(new PieChart.Data("Occupées (" + occ + ")", occ));
        if (maint > 0) chartStatuts.getData().add(new PieChart.Data("Maintenance (" + maint + ")", maint));
        chartStatuts.setAnimated(true);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Table Maisons
    // ─────────────────────────────────────────────────────────────────────────

    private void setupMaisonsTable() {
        if (tableMaisons == null) return;
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        if (colVille != null)
            colVille.setCellValueFactory(new PropertyValueFactory<>("ville"));
        colChambres.setCellValueFactory(new PropertyValueFactory<>("chambres"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colPrix.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean e) {
                super.updateItem(v, e);
                setText(e || v == null ? null : String.format("%,.0f MAD/mois", v));
            }
        });
        colNote.setCellValueFactory(new PropertyValueFactory<>("noteMoyenne"));
        colNote.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean e) {
                super.updateItem(v, e);
                setText(e || v == null ? null : String.format("★ %.1f", v));
            }
        });
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                if (empty || statut == null) { setGraphic(null); return; }
                Label b = new Label(statut.toUpperCase());
                b.getStyleClass().add(getStatutClass(statut));
                setGraphic(b); setText(null);
            }
        });
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit   = new Button("✏️");
            private final Button btnDel    = new Button("🗑️");
            private final Button btnPdf    = new Button("📄");
            private final HBox   box       = new HBox(4, btnEdit, btnPdf, btnDel);
            {
                for (Button b : new Button[]{btnEdit, btnDel, btnPdf}) b.getStyleClass().add("btn-icon");
                btnDel.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                btnEdit.setOnAction(e -> openMaisonForm(getTableView().getItems().get(getIndex())));
                btnDel.setOnAction(e  -> deleteMaison(getTableView().getItems().get(getIndex())));
                btnPdf.setOnAction(e  -> exportMaisonPdf(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
        tableMaisons.setItems(maisonList);
    }

    private void loadMaisons() {
        if (tableMaisons == null) return;
        maisonList.setAll(maisonDAO.findAll());
    }

    @FXML private void handleFilter() {
        String adresse = filterAdresse != null ? filterAdresse.getText().trim() : "";
        String statut  = filterStatut != null ? filterStatut.getValue() : "Tous";
        Double pMin    = parseDouble(filterPrixMin != null ? filterPrixMin.getText() : "");
        Double pMax    = parseDouble(filterPrixMax != null ? filterPrixMax.getText() : "");
        maisonList.setAll(maisonDAO.findByFilters(statut, adresse, pMin, pMax));
    }

    @FXML private void handleResetFilter() {
        if (filterAdresse != null) filterAdresse.clear();
        if (filterStatut  != null) filterStatut.setValue("Tous");
        if (filterPrixMin != null) filterPrixMin.clear();
        if (filterPrixMax != null) filterPrixMax.clear();
        loadMaisons();
    }

    @FXML private void handleAddMaison() { openMaisonForm(null); }

    private void openMaisonForm(Maison maison) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/houserental/fxml/MaisonForm.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(MainApp.getPrimaryStage());
            dialog.setTitle(maison == null ? "➕ Ajouter une maison" : "✏️ Modifier la maison");
            Scene scene = new Scene(loader.load(), 740, 660);
            MainApp.applyTheme(scene);
            MaisonFormController ctrl = loader.getController();
            ctrl.setMaison(maison);
            dialog.setScene(scene);
            dialog.showAndWait();
            loadMaisons(); updateKPIs(); buildCharts();
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Erreur", "Impossible d'ouvrir le formulaire : " + e.getMessage());
        }
    }

    private void deleteMaison(Maison m) {
        if (AlertUtil.showConfirm("Supprimer", "Supprimer « " + m.getAdresse() + " » ?")) {
            if (maisonDAO.delete(m.getId())) {
                loadMaisons(); updateKPIs(); buildCharts();
                AlertUtil.showInfo("Succès", "Maison supprimée.");
            } else {
                AlertUtil.showError("Erreur", "Impossible de supprimer (réservations liées ?)");
            }
        }
    }

    private void exportMaisonPdf(Maison m) {
        AlertUtil.showInfo("Export", "Fiche de la maison :\n" + m.getAdresse() +
            "\nPrix : " + String.format("%,.0f MAD/mois", m.getPrix()) +
            "\nStatut : " + m.getStatut() +
            "\nNote : " + String.format("%.1f ★", m.getNoteMoyenne()));
    }

    @FXML private void handleExportMaisonsExcel() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Choisir le dossier d'export");
        File dir = chooser.showDialog(MainApp.getPrimaryStage());
        if (dir == null) return;
        try {
            String path = ExcelService.getInstance().exportMaisons(maisonDAO.findAll(), dir.getAbsolutePath());
            AlertUtil.showInfo("Export réussi ✅", "Fichier créé :\n" + path);
            java.awt.Desktop.getDesktop().open(new File(path));
        } catch (Exception e) {
            AlertUtil.showError("Erreur export", e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Table Réservations
    // ─────────────────────────────────────────────────────────────────────────

    private void setupLocationsTable() {
        if (tableLocations == null) return;
        colLocMaison.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getAdresseMaison()));
        colLocUser.setCellValueFactory(cd  -> new SimpleStringProperty(cd.getValue().getNomUtilisateur()));
        colLocDebut.setCellValueFactory(cd -> new SimpleStringProperty(
            cd.getValue().getDateDebut() != null ? cd.getValue().getDateDebut().toString() : ""));
        colLocFin.setCellValueFactory(cd -> new SimpleStringProperty(
            cd.getValue().getDateFin() != null ? cd.getValue().getDateFin().toString() : ""));
        colLocMontant.setCellValueFactory(new PropertyValueFactory<>("montant"));
        colLocMontant.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean e) {
                super.updateItem(v, e);
                setText(e || v == null ? null : String.format("%,.0f MAD", v));
            }
        });
        if (colLocStatut != null)
            colLocStatut.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatut()));
        if (colLocPaiement != null)
            colLocPaiement.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatutPaiement()));

        if (colLocActions != null) {
            colLocActions.setCellFactory(col -> new TableCell<>() {
                private final Button btnFacture = new Button("📄 Facture");
                private final HBox   box        = new HBox(4, btnFacture);
                {
                    btnFacture.getStyleClass().add("btn-icon");
                    btnFacture.setOnAction(e -> genererFacture(getTableView().getItems().get(getIndex())));
                }
                @Override protected void updateItem(Void v, boolean empty) {
                    super.updateItem(v, empty);
                    setGraphic(empty ? null : box);
                }
            });
        }

        tableLocations.setItems(locationList);
    }

    private void loadLocations() {
        if (tableLocations == null) return;
        locationList.setAll(locationDAO.findAll());
    }

    private void genererFacture(Location loc) {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Choisir le dossier de sauvegarde");
        File dir = chooser.showDialog(MainApp.getPrimaryStage());
        if (dir == null) return;
        try {
            String path = PdfService.getInstance().genererFacture(loc, dir.getAbsolutePath());
            AlertUtil.showInfo("Facture générée ✅", "Fichier : " + path);
            java.awt.Desktop.getDesktop().open(new File(path));
        } catch (Exception e) {
            AlertUtil.showError("Erreur PDF", e.getMessage());
        }
    }

    @FXML private void handleRefreshLocations() { loadLocations(); }

    @FXML private void handleExportLocationsExcel() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Choisir le dossier d'export");
        File dir = chooser.showDialog(MainApp.getPrimaryStage());
        if (dir == null) return;
        try {
            String path = ExcelService.getInstance().exportLocations(locationDAO.findAll(), dir.getAbsolutePath());
            AlertUtil.showInfo("Export réussi ✅", "Fichier créé :\n" + path);
            java.awt.Desktop.getDesktop().open(new File(path));
        } catch (Exception e) {
            AlertUtil.showError("Erreur export", e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Table Utilisateurs
    // ─────────────────────────────────────────────────────────────────────────

    private void setupUsersTable() {
        if (tableUsers == null) return;
        colUserId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUserNom.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getNomComplet()));
        colUserEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colUserRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        if (colUserStatut != null) {
            colUserStatut.setCellValueFactory(new PropertyValueFactory<>("statutCompte"));
            colUserStatut.setCellFactory(col -> new TableCell<>() {
                @Override protected void updateItem(String statut, boolean empty) {
                    super.updateItem(statut, empty);
                    if (empty || statut == null) { setGraphic(null); setText(null); return; }
                    Label badge = new Label(statut);
                    badge.getStyleClass().add(switch (statut.toLowerCase()) {
                        case "actif" -> "badge-success";
                        case "suspendu" -> "badge-warning";
                        default -> "badge-danger";
                    });
                    setGraphic(badge);
                    setText(null);
                }
            });
        }

        if (colUserActions != null) {
    colUserActions.setCellFactory(col -> new TableCell<>() {
        private final Button btnRole       = new Button("🎭 Rôle");
        private final Button btnActiver    = new Button("✅ Activer");
        private final Button btnDesactiver = new Button("⛔ Désactiver");
        private final Button btnSuspendre  = new Button("⏸️ Suspendre");
        private final Button btnMdp        = new Button("🔑 Mot de passe");
        private final Button btnReset      = new Button("🔄 Réinitialiser");
        private final Button btnConn       = new Button("📡 Connexions");
        private final Button btnRes        = new Button("📅 Réservations");

        private final HBox box = new HBox(4,
            btnRole, btnActiver, btnDesactiver, btnSuspendre,
            btnMdp, btnReset, btnConn, btnRes
        );

        {
            for (Button b : new Button[]{btnRole, btnActiver, btnDesactiver, btnSuspendre,
                                         btnMdp, btnReset, btnConn, btnRes}) {
                b.getStyleClass().add("btn-icon");
            }

            btnRole.setTooltip(new Tooltip("Modifier le rôle"));
            btnActiver.setTooltip(new Tooltip("Activer le compte"));
            btnDesactiver.setTooltip(new Tooltip("Désactiver le compte"));
            btnSuspendre.setTooltip(new Tooltip("Suspendre le compte"));
            btnMdp.setTooltip(new Tooltip("Modifier le mot de passe"));
            btnReset.setTooltip(new Tooltip("Réinitialiser le mot de passe"));
            btnConn.setTooltip(new Tooltip("Historique des connexions"));
            btnRes.setTooltip(new Tooltip("Historique des réservations"));

            btnRole.setOnAction(e       -> changeRole(getTableView().getItems().get(getIndex())));
            btnActiver.setOnAction(e    -> updateUserStatus(getTableView().getItems().get(getIndex()), "Actif"));
            btnDesactiver.setOnAction(e -> updateUserStatus(getTableView().getItems().get(getIndex()), "Désactivé"));
            btnSuspendre.setOnAction(e  -> updateUserStatus(getTableView().getItems().get(getIndex()), "Suspendu"));
            btnMdp.setOnAction(e        -> modifierMotDePasse(getTableView().getItems().get(getIndex())));
            btnReset.setOnAction(e      -> resetMotDePasse(getTableView().getItems().get(getIndex())));
            btnConn.setOnAction(e       -> showConnexions(getTableView().getItems().get(getIndex())));
            btnRes.setOnAction(e        -> showReservationsUser(getTableView().getItems().get(getIndex())));
        }

        @Override
protected void updateItem(Void v, boolean empty) {
    super.updateItem(v, empty);
    if (empty || getIndex() >= getTableView().getItems().size()) {
        setGraphic(null);
        return;
    }
    Utilisateur u = getTableView().getItems().get(getIndex());
    btnActiver.setDisable("Actif".equals(u.getStatutCompte()));
    btnDesactiver.setDisable(u.isAdmin() || "Désactivé".equals(u.getStatutCompte()));
    btnSuspendre.setDisable(u.isAdmin() || "Suspendu".equals(u.getStatutCompte()));
    setGraphic(box);
}
    });
}
tableUsers.setItems(userList);
    }

    private void updateUserStatus(Utilisateur u, String statut) {
        if (u == null) return;
        if (u.isAdmin() && !"Actif".equalsIgnoreCase(statut)) {
            AlertUtil.showWarning("Action interdite", "Impossible de desactiver ou suspendre un administrateur.");
            return;
        }
        if (userDAO.setStatutCompte(u.getId(), statut)) {
            AlertUtil.showInfo("Compte utilisateur", "Statut mis a jour : " + statut);
            loadUsers();
        } else {
            AlertUtil.showError("Compte utilisateur", "Impossible de modifier le statut.");
        }
    }

    private void modifierMotDePasse(Utilisateur u) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Modifier mot de passe");
        dialog.setHeaderText("Nouveau mot de passe pour " + u.getNomComplet());
        dialog.setContentText("Mot de passe :");
        dialog.showAndWait().ifPresent(pwd -> {
            if (pwd.trim().length() < 6) {
                AlertUtil.showWarning("Mot de passe", "Le mot de passe doit contenir au moins 6 caracteres.");
                return;
            }
            if (userDAO.changerMotDePasse(u.getId(), pwd.trim())) AlertUtil.showInfo("Mot de passe", "Mot de passe modifie.");
            else AlertUtil.showError("Mot de passe", "Modification impossible.");
        });
    }

    private void resetMotDePasse(Utilisateur u) {
        String nouveau = "Change123";
        if (!AlertUtil.showConfirm("Reinitialiser", "Reinitialiser le mot de passe de " + u.getNomComplet() + " ?\nNouveau mot de passe : " + nouveau)) return;
        if (userDAO.changerMotDePasse(u.getId(), nouveau)) AlertUtil.showInfo("Mot de passe reinitialise", "Nouveau mot de passe : " + nouveau);
        else AlertUtil.showError("Mot de passe", "Reinitialisation impossible.");
    }

    private void showConnexions(Utilisateur u) {
        showListDialog("Historique des connexions", u.getNomComplet(), userDAO.historiqueConnexions(u.getId()));
    }

    private void showReservationsUser(Utilisateur u) {
        List<String> rows = locationDAO.findByUtilisateur(u.getId()).stream()
            .map(l -> String.format("#%d | %s | %s au %s | %,.0f MAD | %s/%s",
                l.getId(), l.getAdresseMaison(), l.getDateDebut(), l.getDateFin(),
                l.getMontant(), l.getStatut(), l.getStatutPaiement()))
            .toList();
        showListDialog("Historique des reservations", u.getNomComplet(), rows);
    }

    private void showListDialog(String title, String header, List<String> rows) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        ListView<String> list = new ListView<>();
        list.setPrefSize(720, 360);
        list.getItems().setAll(rows == null || rows.isEmpty() ? List.of("Aucune donnee.") : rows);
        dialog.getDialogPane().setContent(list);
        dialog.showAndWait();
    }

    private void loadUsers() {
        if (tableUsers == null) return;
        userList.setAll(userDAO.findAll());
    }

    private void changeRole(Utilisateur u) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(u.getRole(),
            List.of("locataire", "proprietaire", "admin"));
        dialog.setTitle("Changer le rôle");
        dialog.setHeaderText(null);
        dialog.setContentText("Nouveau rôle pour " + u.getNomComplet() + " :");
        dialog.showAndWait().ifPresent(role -> {
            u.setRole(role);
            userDAO.update(u);
            loadUsers();
        });
    }

    @FXML private void handleExportUsersExcel() {
        DirectoryChooser chooser = new DirectoryChooser();
        File dir = chooser.showDialog(MainApp.getPrimaryStage());
        if (dir == null) return;
        try {
            String path = ExcelService.getInstance().exportUtilisateurs(userDAO.findAll(), dir.getAbsolutePath());
            AlertUtil.showInfo("Export réussi ✅", "Fichier créé :\n" + path);
            java.awt.Desktop.getDesktop().open(new File(path));
        } catch (Exception e) {
            AlertUtil.showError("Erreur export", e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Table Avis
    // ─────────────────────────────────────────────────────────────────────────

    private void setupAvisTable() {
        if (tableAvis == null) return;
        colAvisMaison.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getAdresseMaison()));
        colAvisUser.setCellValueFactory(cd  -> new SimpleStringProperty(cd.getValue().getNomUtilisateur()));
        colAvisNote.setCellValueFactory(cd  -> new SimpleStringProperty(cd.getValue().getEtoiles()));
        colAvisCommentaire.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getCommentaire()));
        colAvisDate.setCellValueFactory(cd -> new SimpleStringProperty(
            cd.getValue().getDateAvis() != null ? cd.getValue().getDateAvis().toString() : ""));

        if (colAvisActions != null) {
            colAvisActions.setCellFactory(col -> new TableCell<>() {
                private final Button btnDel = new Button("🗑️");
                {
                    btnDel.getStyleClass().add("btn-icon");
                    btnDel.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                    btnDel.setOnAction(e -> {
                        Avis a = getTableView().getItems().get(getIndex());
                        if (AlertUtil.showConfirm("Supprimer", "Supprimer cet avis ?")) {
                            avisDAO.delete(a.getId());
                            loadAvis();
                        }
                    });
                }
                @Override protected void updateItem(Void v, boolean empty) {
                    super.updateItem(v, empty);
                    setGraphic(empty ? null : btnDel);
                }
            });
        }
        tableAvis.setItems(avisList);
    }

    private void loadAvis() {
        if (tableAvis == null) return;
        // Charger tous les avis de toutes les maisons
        List<Avis> all = maisonDAO.findAll().stream()
            .flatMap(m -> avisDAO.findByMaison(m.getId()).stream())
            .toList();
        avisList.setAll(all);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Setup filtres & divers
    // ─────────────────────────────────────────────────────────────────────────

    private void setupFinanceTables() {
        if (tablePaiements != null) {
            colPayTx.setCellValueFactory(new PropertyValueFactory<>("numeroTransaction"));
            colPayLocataire.setCellValueFactory(new PropertyValueFactory<>("nomLocataire"));
            colPayMaison.setCellValueFactory(new PropertyValueFactory<>("nomMaison"));
            colPayMontant.setCellValueFactory(new PropertyValueFactory<>("montant"));
            colPayCommission.setCellValueFactory(new PropertyValueFactory<>("commissionPlateforme"));
            colPayDate.setCellValueFactory(new PropertyValueFactory<>("datePaiement"));
            tablePaiements.setItems(paiementList);
        }
        if (tableRevenus != null) {
            colRevProprio.setCellValueFactory(new PropertyValueFactory<>("nomProprietaire"));
            colRevNb.setCellValueFactory(new PropertyValueFactory<>("nbPaiements"));
            colRevBrut.setCellValueFactory(new PropertyValueFactory<>("revenuBrut"));
            colRevCommission.setCellValueFactory(new PropertyValueFactory<>("commission"));
            colRevNet.setCellValueFactory(new PropertyValueFactory<>("revenuNet"));
            tableRevenus.setItems(revenuList);
        }
    }

    private void loadFinance() {
        if (fieldCommission != null)
            fieldCommission.setText(String.format("%.0f", parametreDAO.getDouble("commission_plateforme", 12)));
        if (fieldTarifEte != null && tarifDAO.findBySaison("ete") != null)
            fieldTarifEte.setText(String.format("%.0f", tarifDAO.findBySaison("ete").getPourcentage()));
        if (fieldTarifHiver != null && tarifDAO.findBySaison("hiver") != null)
            fieldTarifHiver.setText(String.format("%.0f", tarifDAO.findBySaison("hiver").getPourcentage()));
        if (fieldTarifBasse != null && tarifDAO.findBySaison("basse_saison") != null)
            fieldTarifBasse.setText(String.format("%.0f", tarifDAO.findBySaison("basse_saison").getPourcentage()));
        paiementList.setAll(paiementDAO.findAll());
        revenuList.setAll(paiementDAO.revenusParProprietaire());
    }

    @FXML
    private void handleSaveFinanceConfig() {
        Double commission = parseDouble(fieldCommission != null ? fieldCommission.getText() : "12");
        Double ete = parseDouble(fieldTarifEte != null ? fieldTarifEte.getText() : "25");
        Double hiver = parseDouble(fieldTarifHiver != null ? fieldTarifHiver.getText() : "20");
        Double basse = parseDouble(fieldTarifBasse != null ? fieldTarifBasse.getText() : "-10");
        parametreDAO.setValue("commission_plateforme", String.valueOf(commission != null ? commission : 12), "Commission admin en pourcentage");
        tarifDAO.save("ete", "mer", ete != null ? ete : 25, true);
        tarifDAO.save("hiver", "montagne", hiver != null ? hiver : 20, true);
        tarifDAO.save("basse_saison", "toutes", basse != null ? basse : -10, true);
        AlertUtil.showInfo("Configuration", "Parametres financiers enregistres.");
        loadFinance();
    }

    @FXML
    private void handleAddPromotion() {
        if (fieldPromoCode == null || fieldPromoPct == null) return;
        String code = fieldPromoCode.getText().trim().toUpperCase();
        Double pct = parseDouble(fieldPromoPct.getText());
        if (code.isBlank() || pct == null || pct <= 0 || pct > 100) {
            AlertUtil.showWarning("Promotion", "Code ou pourcentage invalide.");
            return;
        }
        Promotion p = new Promotion();
        p.setCode(code);
        p.setDescription(fieldPromoDesc != null ? fieldPromoDesc.getText().trim() : "");
        p.setType("code");
        p.setPourcentage(pct);
        p.setActif(true);
        if (promotionDAO.insert(p)) {
            AlertUtil.showInfo("Promotion", "Code promo ajoute.");
            fieldPromoCode.clear();
            if (fieldPromoDesc != null) fieldPromoDesc.clear();
            fieldPromoPct.clear();
        } else {
            AlertUtil.showError("Promotion", "Impossible d'ajouter ce code.");
        }
    }

    @FXML
    private void handleRefreshFinance() {
        loadFinance();
    }

    private void setupFilters() {
        if (filterStatut != null)
            filterStatut.setItems(FXCollections.observableArrayList(
                "Tous","disponible","occupée","maintenance","hors_service"));
        if (filterStatut != null) filterStatut.setValue("Tous");
    }

    @FXML private void handleToggleDarkMode() { MainApp.toggleDarkMode(); }

    @FXML
    private void handleAdminProfile() {
        Utilisateur admin = SessionManager.getInstance().getCurrentUser();
        if (admin == null) return;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Profil administrateur");
        dialog.setHeaderText("Modifier mes informations");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField prenom = new TextField(admin.getPrenom());
        TextField nom = new TextField(admin.getNom());
        TextField email = new TextField(admin.getEmail());
        TextField telephone = new TextField(admin.getTelephone());
        TextField avatar = new TextField(admin.getAvatar());
        PasswordField nouveauMdp = new PasswordField();
        nouveauMdp.setPromptText("Laisser vide pour ne pas changer");
        Button choisirPhoto = new Button("Choisir photo");
        choisirPhoto.getStyleClass().add("btn-outline");
        choisirPhoto.setTooltip(new Tooltip("Modifier la photo de profil"));
        choisirPhoto.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Choisir une photo de profil");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
            File file = chooser.showOpenDialog(MainApp.getPrimaryStage());
            if (file != null) avatar.setText(file.getAbsolutePath());
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Prénom"), prenom);
        grid.addRow(1, new Label("Nom"), nom);
        grid.addRow(2, new Label("Email"), email);
        grid.addRow(3, new Label("Téléphone"), telephone);
        grid.addRow(4, new Label("Photo"), new HBox(8, avatar, choisirPhoto));
        grid.addRow(5, new Label("Nouveau mot de passe"), nouveauMdp);
        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().filter(bt -> bt == ButtonType.OK).ifPresent(bt -> {
            if (prenom.getText().trim().isEmpty() || nom.getText().trim().isEmpty() || email.getText().trim().isEmpty()) {
                AlertUtil.showWarning("Profil", "Prénom, nom et email sont obligatoires.");
                return;
            }
            admin.setPrenom(prenom.getText().trim());
            admin.setNom(nom.getText().trim());
            admin.setEmail(email.getText().trim());
            admin.setTelephone(telephone.getText().trim());
            admin.setAvatar(avatar.getText().trim());
            if (userDAO.updateProfil(admin)) {
                if (!nouveauMdp.getText().isBlank()) userDAO.changerMotDePasse(admin.getId(), nouveauMdp.getText());
                lblAdminName.setText(admin.getNomComplet());
                AlertUtil.showInfo("Profil", "Profil administrateur mis à jour.");
            } else {
                AlertUtil.showError("Profil", "Impossible de mettre à jour le profil.");
            }
        });
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().logout();
        try { MainApp.loadLoginScreen(); }
        catch (IOException e) { e.printStackTrace(); }
    }

    @FXML private void handleRefreshDashboard() { refreshAll(); }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private String getStatutClass(String statut) {
        return switch (statut == null ? "" : statut.toLowerCase()) {
            case "disponible"  -> "badge-success";
            case "occupée"     -> "badge-danger";
            case "maintenance" -> "badge-warning";
            default            -> "badge-info";
        };
    }

    private Double parseDouble(String s) {
        try { return s == null || s.isBlank() ? null : Double.parseDouble(s); }
        catch (NumberFormatException e) { return null; }
    }
}
