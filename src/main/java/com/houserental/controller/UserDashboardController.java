package com.houserental.controller;

import com.houserental.MainApp;
import com.houserental.dao.*;
import com.houserental.model.*;
import com.houserental.service.ReservationService;
import com.houserental.util.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

/**
 * UserDashboardController — espace UNIQUE pour Locataire ET Proprietaire.
 *
 * Les deux roles voient les memes onglets :
 *   1. Chercher une maison  → tout le monde peut voir et reserver
 *   2. Mes reservations     → ses propres reservations
 *   3. Mes maisons          → SEULEMENT le proprietaire (retire par code pour locataire)
 *   4. Avis
 *   5. Notifications
 */
public class UserDashboardController {

    // Topbar
    @FXML private Label    lblUserName;
    @FXML private Label    lblNotifBadge;
    @FXML private Button   btnDarkMode;

    // Recherche
    @FXML private TextField        searchField;
    @FXML private ComboBox<String> filterVille;
    @FXML private TextField        filterPrixMin;
    @FXML private TextField        filterPrixMax;
    @FXML private ComboBox<String> filterChambres;
    @FXML private ComboBox<String> filterTri;
    @FXML private CheckBox         cbWifi;
    @FXML private CheckBox         cbPiscine;
    @FXML private CheckBox         cbParking;
    @FXML private CheckBox         cbClim;
    @FXML private FlowPane         flowMaisons;
    @FXML private FlowPane         flowFavoris;
    @FXML private Label            lblNbResultats;

    // Reservations
    @FXML private TableView<Location>           tableReservations;
    @FXML private TableColumn<Location,String>  colResMaison;
    @FXML private TableColumn<Location,String>  colResDebut;
    @FXML private TableColumn<Location,String>  colResFin;
    @FXML private TableColumn<Location,String>  colResJours;
    @FXML private TableColumn<Location,Double>  colResMontant;
    @FXML private TableColumn<Location,Double>  colResPaye;
    @FXML private TableColumn<Location,String>  colResStatut;
    @FXML private TableColumn<Location,String>  colResStatutPai;
    @FXML private TableColumn<Location,Void>    colResActions;

    // Mes Maisons (proprietaire seulement)
    @FXML private TabPane                       mainTabPane;
    @FXML private Tab                           tabMesMaisons;
    @FXML private Label                         lblMesMaisons;
    @FXML private Label                         lblMesDisponibles;
    @FXML private Label                         lblMesOccupees;
    @FXML private Label                         lblMesRevenus;
    @FXML private TableView<Maison>             tableMesMaisons;
    @FXML private TableColumn<Maison,Integer>   colMId;
    @FXML private TableColumn<Maison,String>    colMAdresse;
    @FXML private TableColumn<Maison,String>    colMVille;
    @FXML private TableColumn<Maison,Integer>   colMChambres;
    @FXML private TableColumn<Maison,Double>    colMPrix;
    @FXML private TableColumn<Maison,String>    colMStatut;
    @FXML private TableColumn<Maison,Double>    colMNote;
    @FXML private TableColumn<Maison,Void>      colMActions;

    // Avis
    @FXML private Label                     lblTitreAvis;
    @FXML private TableView<Avis>           tableAvis;
    @FXML private TableColumn<Avis,String>  colAvisMaison;
    @FXML private TableColumn<Avis,String>  colAvisUser;
    @FXML private TableColumn<Avis,String>  colAvisNote;
    @FXML private TableColumn<Avis,String>  colAvisCommentaire;
    @FXML private TableColumn<Avis,String>  colAvisDate;

    // Notifications
    @FXML private VBox vboxNotifications;

    // DAO
    private final MaisonDAO          maisonDAO   = MaisonDAO.getInstance();
    private final LocationDAO        locationDAO = LocationDAO.getInstance();
    private final AvisDAO            avisDAO     = AvisDAO.getInstance();
    private final NotificationDAO    notifDAO    = NotificationDAO.getInstance();
    private final FavoriDAO          favoriDAO   = FavoriDAO.getInstance();
    private final ReservationService service     = ReservationService.getInstance();

    private final ObservableList<Location> reservationList = FXCollections.observableArrayList();
    private final ObservableList<Maison>   maisonList      = FXCollections.observableArrayList();
    private final ObservableList<Avis>     avisList        = FXCollections.observableArrayList();

    // =========================================================================
    //  INITIALISATION
    // =========================================================================

    @FXML
    public void initialize() {
        Utilisateur user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        // Nom + role dans la topbar
        lblUserName.setText("Bonjour, " + user.getPrenom()
            + "  (" + user.getRole() + ")");

        // Si locataire → retirer l'onglet "Mes maisons"
        if (!user.isProprietaire() && mainTabPane != null && tabMesMaisons != null) {
            mainTabPane.getTabs().remove(tabMesMaisons);
        }

        // Setup commun
        setupFiltres();
        setupTableReservations();
        setupTableAvis();

        // Charger les donnees
        chargerMaisons(maisonDAO.findDisponibles());
        chargerReservations(user);
        chargerAvis(user);
        chargerFavoris();
        chargerNotifications();
        updateNotifBadge();

        // Si proprietaire → setup et charger ses maisons
        if (user.isProprietaire()) {
            setupTableMesMaisons();
            chargerMesMaisons(user.getId());
            lblTitreAvis.setText("Avis recus sur mes maisons");
        }
    }

    // =========================================================================
    //  ONGLET 1 : RECHERCHE + CARTES MAISONS
    // =========================================================================

    private void setupFiltres() {
        filterVille.getItems().add("Toutes");
        filterVille.getItems().addAll(maisonDAO.findVilles());
        filterVille.setValue("Toutes");

        filterChambres.getItems().addAll("Toutes", "1+", "2+", "3+", "4+", "5+");
        filterChambres.setValue("Toutes");

        filterTri.getItems().addAll("Plus recent", "Prix croissant", "Prix decroissant", "Meilleures notes");
        filterTri.setValue("Plus recent");

        searchField.textProperty().addListener((obs, old, val) -> handleFilter());
    }

    @FXML
    private void handleFilter() {
        String  search   = searchField.getText().trim();
        String  ville    = filterVille.getValue();
        Double  prixMin  = toDouble(filterPrixMin.getText());
        Double  prixMax  = toDouble(filterPrixMax.getText());
        Integer chambres = toChambres(filterChambres.getValue());
        boolean wifi     = cbWifi.isSelected();
        boolean piscine  = cbPiscine.isSelected();
        boolean parking  = cbParking.isSelected();
        boolean clim     = cbClim.isSelected();
        String  tri      = toTri(filterTri.getValue());

        chargerMaisons(maisonDAO.findByFilters(
            "disponible", ville, search, prixMin, prixMax,
            chambres, wifi, piscine, parking, clim, tri));
    }

    @FXML
    private void handleResetFilter() {
        searchField.clear();
        filterVille.setValue("Toutes");
        filterPrixMin.clear();
        filterPrixMax.clear();
        filterChambres.setValue("Toutes");
        filterTri.setValue("Plus recent");
        cbWifi.setSelected(false);
        cbPiscine.setSelected(false);
        cbParking.setSelected(false);
        cbClim.setSelected(false);
        chargerMaisons(maisonDAO.findDisponibles());
    }

    private void chargerMaisons(List<Maison> maisons) {
        flowMaisons.getChildren().clear();
        lblNbResultats.setText(maisons.size() + " maison(s) trouvee(s)");

        if (maisons.isEmpty()) {
            Label vide = new Label("Aucune maison ne correspond a vos criteres.");
            vide.setStyle("-fx-font-size:14px; -fx-text-fill:#aaa; -fx-padding:50px;");
            flowMaisons.getChildren().add(vide);
            return;
        }
        for (Maison m : maisons) {
            flowMaisons.getChildren().add(creerCarte(m));
        }
    }

    private VBox creerCarte(Maison m) {
        VBox card = new VBox(0);
        card.getStyleClass().add("house-card");
        card.setPrefWidth(285);
        card.setMaxWidth(285);

        // Image
        ImageView img = new ImageView();
        img.setFitWidth(285); img.setFitHeight(180); img.setPreserveRatio(false);
        ImageUtil.setImage(img, m.getImagePrincipale(), 285, 180);
        StackPane imgPane = new StackPane(img);
        if (m.getNbAvis() > 0) {
            Label note = new Label(String.format("%.1f (%d avis)", m.getNoteMoyenne(), m.getNbAvis()));
            note.getStyleClass().add("card-rating-badge");
            StackPane.setAlignment(note, Pos.BOTTOM_LEFT);
            StackPane.setMargin(note, new Insets(0, 0, 8, 8));
            imgPane.getChildren().add(note);
        }

        // Contenu
        VBox content = new VBox(6);
        content.setPadding(new Insets(12, 14, 14, 14));

        Label prix = new Label(String.format("%,.0f MAD/mois", m.getPrix()));
        prix.getStyleClass().add("card-price");

        Label adresse = new Label("  " + m.getAdresse()
            + (m.getVille() != null && !m.getVille().isEmpty() ? " - " + m.getVille() : ""));
        adresse.getStyleClass().add("card-address");
        adresse.setWrapText(true);

        HBox infos = new HBox(12);
        infos.setAlignment(Pos.CENTER_LEFT);
        Label ch  = new Label(m.getChambres() + " ch.");
        Label su  = new Label((int) m.getSurface() + " m2");
        Label sdb = new Label(m.getSallesDeBain() + " SDB");
        for (Label l : new Label[]{ch, su, sdb}) l.getStyleClass().add("card-info");
        infos.getChildren().addAll(ch, su, sdb);

        Button btnFavori = new Button("Favori");
        btnFavori.getStyleClass().add("btn-outline");
        btnFavori.setMaxWidth(Double.MAX_VALUE);
        btnFavori.setOnAction(e -> toggleFavori(m));

        Button btnDetail = new Button("Voir et reserver");
        btnDetail.getStyleClass().add("btn-primary");
        btnDetail.setMaxWidth(Double.MAX_VALUE);
        btnDetail.setOnAction(e -> ouvrirDetail(m));

        content.getChildren().addAll(prix, adresse, infos);
        if (!m.getEquipementsIcons().isEmpty()) {
            Label eq = new Label(m.getEquipementsIcons());
            content.getChildren().add(eq);
        }
        HBox actions = new HBox(8, btnFavori, btnDetail);
        HBox.setHgrow(btnFavori, Priority.ALWAYS);
        HBox.setHgrow(btnDetail, Priority.ALWAYS);
        content.getChildren().add(actions);

        card.getChildren().addAll(imgPane, content);
        card.setOnMouseEntered(e -> card.setStyle(
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.25),16,0,0,6); -fx-cursor:hand;"));
        card.setOnMouseExited(e -> card.setStyle(""));
        return card;
    }

    private void ouvrirDetail(Maison m) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/houserental/fxml/MaisonDetail.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(MainApp.getPrimaryStage());
            dialog.setTitle(m.getAdresse());
            Scene scene = new Scene(loader.load(), 980, 760);
            MainApp.applyTheme(scene);
            MaisonDetailController ctrl = loader.getController();
            ctrl.setMaison(m);
            dialog.setScene(scene);
            dialog.setMinWidth(760);
            dialog.setMinHeight(560);
            dialog.setResizable(true);
            dialog.showAndWait();
            // Rafraichir apres reservation
            chargerMaisons(maisonDAO.findDisponibles());
            chargerReservations(SessionManager.getInstance().getCurrentUser());
            updateNotifBadge();
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Erreur", "Impossible d'ouvrir le detail : " + e.getMessage());
        }
    }

    private void toggleFavori(Maison maison) {
        Utilisateur user = SessionManager.getInstance().getCurrentUser();
        if (user == null || maison == null) return;
        if (favoriDAO.isFavori(user.getId(), maison.getId())) {
            favoriDAO.remove(user.getId(), maison.getId());
            AlertUtil.showInfo("Favoris", "Maison retiree des favoris.");
        } else {
            favoriDAO.add(user.getId(), maison.getId());
            AlertUtil.showInfo("Favoris", "Maison ajoutee aux favoris.");
        }
        chargerFavoris();
    }

    @FXML
    private void handleRefreshFavoris() {
        chargerFavoris();
    }

    private void chargerFavoris() {
        if (flowFavoris == null || SessionManager.getInstance().getCurrentUser() == null) return;
        flowFavoris.getChildren().clear();
        List<Maison> favoris = favoriDAO.findByUtilisateur(SessionManager.getInstance().getCurrentUser().getId());
        if (favoris.isEmpty()) {
            Label vide = new Label("Aucune maison favorite.");
            vide.setStyle("-fx-font-size:14px; -fx-text-fill:#aaa; -fx-padding:50px;");
            flowFavoris.getChildren().add(vide);
            return;
        }
        favoris.forEach(m -> flowFavoris.getChildren().add(creerCarte(m)));
    }

    // =========================================================================
    //  ONGLET 2 : MES RESERVATIONS (locataire + proprietaire)
    // =========================================================================

    private void setupTableReservations() {
        colResMaison.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getAdresseMaison()));
        colResDebut.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getDateDebut() != null ?
                cd.getValue().getDateDebut().toString() : ""));
        colResFin.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getDateFin() != null ?
                cd.getValue().getDateFin().toString() : ""));
        colResJours.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getNbJours() + " j"));
        colResMontant.setCellValueFactory(new PropertyValueFactory<>("montant"));
        colResMontant.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean e) {
                super.updateItem(v, e);
                setText(e || v == null ? null : String.format("%,.0f MAD", v));
            }
        });
        colResPaye.setCellValueFactory(new PropertyValueFactory<>("montantPaye"));
        colResPaye.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean e) {
                super.updateItem(v, e);
                setText(e || v == null ? null : String.format("%,.0f MAD", v));
            }
        });
        colResStatut.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getStatut()));
        colResStatut.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); return; }
                Label b = new Label(s.toUpperCase());
                b.getStyleClass().add(statutClass(s));
                setGraphic(b); setText(null);
            }
        });
        colResStatutPai.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getStatutPaiement()));

        // Boutons actions
        colResActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnAnnuler  = new Button("Annuler");
            private final Button btnModifier = new Button("Modifier");
            private final Button btnPayer    = new Button("Payer");
            private final HBox   box         = new HBox(4, btnModifier, btnPayer, btnAnnuler);
            {
                for (Button b : new Button[]{btnAnnuler, btnModifier, btnPayer})
                    b.getStyleClass().add("btn-icon");
                btnAnnuler.setStyle("-fx-background-color:#e74c3c; -fx-text-fill:white;");
                btnAnnuler.setOnAction(e ->
                    handleAnnuler(getTableView().getItems().get(getIndex())));
                btnModifier.setOnAction(e ->
                    handleModifier(getTableView().getItems().get(getIndex())));
                btnPayer.setOnAction(e ->
                    handlePayer(getTableView().getItems().get(getIndex())));
                box.setAlignment(Pos.CENTER);
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                Location loc = getTableView().getItems().get(getIndex());
                btnAnnuler.setDisable(!loc.isAnnulable());
                btnModifier.setDisable(!loc.isAnnulable());
                btnPayer.setDisable(loc.getMontantRestant() <= 0);
                setGraphic(box);
            }
        });
        tableReservations.setItems(reservationList);
    }

    private void chargerReservations(Utilisateur user) {
        // Les deux roles voient leurs propres reservations
        reservationList.setAll(locationDAO.findByUtilisateur(user.getId()));
    }

    private void handleAnnuler(Location loc) {
        double pen = loc.calculerPenaliteAnnulation();
        String msg = "Annuler cette reservation ?\n\nMaison : " + loc.getAdresseMaison()
            + "\nDu " + loc.getDateDebut() + " au " + loc.getDateFin()
            + "\n\n" + (pen > 0
                ? String.format("Penalite : %.0f MAD (%.0f%%)", pen, (pen / loc.getMontant()) * 100)
                : "Annulation sans frais.");
        if (AlertUtil.showConfirm("Confirmer l'annulation", msg)) {
            ReservationService.Result r = service.annuler(loc);
            if (r.isSuccess()) {
                AlertUtil.showInfo("Annulation effectuee", r.getMessage());
                chargerReservations(SessionManager.getInstance().getCurrentUser());
                chargerMaisons(maisonDAO.findDisponibles());
                updateNotifBadge();
            } else {
                AlertUtil.showError("Erreur", r.getMessage());
            }
        }
    }

    private void handleModifier(Location loc) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/houserental/fxml/ModifierReservation.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(MainApp.getPrimaryStage());
            dialog.setTitle("Modifier la reservation");
            Scene scene = new Scene(loader.load(), 500, 380);
            MainApp.applyTheme(scene);
            ModifierReservationController ctrl = loader.getController();
            ctrl.setLocation(loc);
            dialog.setScene(scene);
            dialog.showAndWait();
            chargerReservations(SessionManager.getInstance().getCurrentUser());
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void handlePayer(Location loc) {
        double restant = loc.getMontantRestant();
        if (restant <= 0) {
            AlertUtil.showInfo("Deja paye", "Cette reservation est entierement payee.");
            return;
        }
        if (PaymentDialogUtil.showPaymentDialog(tableReservations.getScene().getWindow(), loc)) {
            chargerReservations(SessionManager.getInstance().getCurrentUser());
            chargerNotifications();
            updateNotifBadge();
        }
    }

    // =========================================================================
    //  ONGLET 3 : MES MAISONS (proprietaire seulement)
    // =========================================================================

    private void setupTableMesMaisons() {
        if (tableMesMaisons == null) return;
        colMId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colMAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        colMVille.setCellValueFactory(new PropertyValueFactory<>("ville"));
        colMChambres.setCellValueFactory(new PropertyValueFactory<>("chambres"));
        colMPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colMPrix.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean e) {
                super.updateItem(v, e);
                setText(e || v == null ? null : String.format("%,.0f MAD/mois", v));
            }
        });
        colMStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colMStatut.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); return; }
                Label b = new Label(s.toUpperCase());
                b.getStyleClass().add(statutClass(s));
                setGraphic(b); setText(null);
            }
        });
        colMNote.setCellValueFactory(new PropertyValueFactory<>("noteMoyenne"));
        colMNote.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean e) {
                super.updateItem(v, e);
                setText(e || v == null ? null : String.format("%.1f", v));
            }
        });
        colMActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button("Modifier");
            private final Button btnDel  = new Button("Supprimer");
            private final HBox   box     = new HBox(4, btnEdit, btnDel);
            {
                btnEdit.getStyleClass().add("btn-icon");
                btnDel.getStyleClass().add("btn-icon");
                btnDel.setStyle("-fx-background-color:#e74c3c; -fx-text-fill:white;");
                btnEdit.setOnAction(e ->
                    ouvrirFormMaison(getTableView().getItems().get(getIndex())));
                btnDel.setOnAction(e ->
                    supprimerMaison(getTableView().getItems().get(getIndex())));
                box.setAlignment(Pos.CENTER);
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
        tableMesMaisons.setItems(maisonList);
    }

    private void chargerMesMaisons(int userId) {
        if (tableMesMaisons == null) return;
        List<Maison> mes = maisonDAO.findByProprietaire(userId);
        maisonList.setAll(mes);

        long dispo = mes.stream().filter(Maison::isDisponible).count();
        long occ   = mes.stream()
            .filter(m -> "occupee".equalsIgnoreCase(m.getStatut())).count();
        double revenus = mes.stream()
            .flatMap(m -> locationDAO.findByMaison(m.getId()).stream())
            .filter(l -> !"annulee".equalsIgnoreCase(l.getStatut()))
            .mapToDouble(Location::getMontantPaye).sum();

        lblMesMaisons.setText(String.valueOf(mes.size()));
        lblMesDisponibles.setText(String.valueOf(dispo));
        lblMesOccupees.setText(String.valueOf(occ));
        lblMesRevenus.setText(String.format("%,.0f MAD", revenus));
    }

    @FXML
    private void handleAddMaison() { ouvrirFormMaison(null); }

    private void ouvrirFormMaison(Maison maison) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/houserental/fxml/MaisonForm.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(MainApp.getPrimaryStage());
            dialog.setTitle(maison == null ? "Ajouter une maison" : "Modifier la maison");
            Scene scene = new Scene(loader.load(), 740, 680);
            MainApp.applyTheme(scene);
            MaisonFormController ctrl = loader.getController();
            ctrl.setMaison(maison);
            dialog.setScene(scene);
            dialog.showAndWait();
            int userId = SessionManager.getInstance().getCurrentUser().getId();
            chargerMesMaisons(userId);
            chargerMaisons(maisonDAO.findDisponibles());
        } catch (IOException e) {
            AlertUtil.showError("Erreur", "Impossible d'ouvrir le formulaire : " + e.getMessage());
        }
    }

    private void supprimerMaison(Maison m) {
        if (AlertUtil.showConfirm("Supprimer",
            "Supprimer la maison \"" + m.getAdresse() + "\" ?")) {
            if (maisonDAO.delete(m.getId())) {
                int userId = SessionManager.getInstance().getCurrentUser().getId();
                chargerMesMaisons(userId);
                chargerMaisons(maisonDAO.findDisponibles());
                AlertUtil.showInfo("Supprimee", "Maison supprimee avec succes.");
            } else {
                AlertUtil.showError("Erreur",
                    "Impossible de supprimer (des reservations sont liees a cette maison).");
            }
        }
    }

    // =========================================================================
    //  ONGLET 4 : AVIS
    // =========================================================================

    private void setupTableAvis() {
        colAvisMaison.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getAdresseMaison()));
        colAvisUser.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getNomUtilisateur()));
        colAvisNote.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getEtoiles()));
        colAvisCommentaire.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getCommentaire()));
        colAvisDate.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getDateAvis() != null ?
                cd.getValue().getDateAvis().toString() : ""));
        tableAvis.setItems(avisList);
    }

    private void chargerAvis(Utilisateur user) {
        if (user.isProprietaire()) {
            // Proprietaire : avis recus sur ses maisons
            List<Avis> tous = maisonDAO.findByProprietaire(user.getId()).stream()
                .flatMap(m -> avisDAO.findByMaison(m.getId()).stream())
                .toList();
            avisList.setAll(tous);
        } else {
            // Locataire : ses propres avis publies
            avisList.setAll(avisDAO.findByUtilisateur(user.getId()));
        }
    }

    // =========================================================================
    //  ONGLET 5 : NOTIFICATIONS
    // =========================================================================

    private void chargerNotifications() {
        if (vboxNotifications == null) return;
        vboxNotifications.getChildren().clear();
        int userId = SessionManager.getInstance().getCurrentUser().getId();
        List<Notification> notifs = notifDAO.findByUtilisateur(userId);

        if (notifs.isEmpty()) {
            Label vide = new Label("Aucune notification.");
            vide.setStyle("-fx-text-fill:#aaa; -fx-padding:20px;");
            vboxNotifications.getChildren().add(vide);
            return;
        }
        for (Notification n : notifs) {
            vboxNotifications.getChildren().add(creerCarteNotif(n));
        }
    }

    private HBox creerCarteNotif(Notification n) {
        HBox card = new HBox(12);
        card.getStyleClass().add(n.isLue() ? "notif-card" : "notif-card-unread");
        card.setPadding(new Insets(12, 16, 12, 16));

        Label icon = new Label(n.getIcon());
        icon.setStyle("-fx-font-size:22px;");

        VBox textes = new VBox(3);
        HBox.setHgrow(textes, Priority.ALWAYS);
        Label titre = new Label(n.getTitre());
        titre.setStyle("-fx-font-weight:bold; -fx-font-size:13px;");
        Label msg = new Label(n.getMessage());
        msg.setWrapText(true);
        msg.setStyle("-fx-font-size:12px; -fx-text-fill:#666;");
        textes.getChildren().addAll(titre, msg);

        card.getChildren().addAll(icon, textes);
        card.setOnMouseClicked(e -> {
            notifDAO.marquerLue(n.getId());
            card.getStyleClass().remove("notif-card-unread");
            card.getStyleClass().add("notif-card");
            updateNotifBadge();
        });
        return card;
    }

    @FXML
    private void handleMarquerToutesLues() {
        int userId = SessionManager.getInstance().getCurrentUser().getId();
        notifDAO.marquerToutesLues(userId);
        chargerNotifications();
        updateNotifBadge();
    }

    private void updateNotifBadge() {
        if (lblNotifBadge == null) return;
        int userId = SessionManager.getInstance().getCurrentUser().getId();
        int count  = notifDAO.countNonLues(userId);
        lblNotifBadge.setText(count > 0 ? String.valueOf(count) : "");
        lblNotifBadge.setVisible(count > 0);
    }

    // =========================================================================
    //  TOPBAR
    // =========================================================================

    @FXML
    private void handleToggleDarkMode() {
        MainApp.toggleDarkMode();
        if (btnDarkMode != null)
            btnDarkMode.setText(MainApp.isDarkMode() ? "Mode clair" : "Mode sombre");
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().logout();
        try { MainApp.loadLoginScreen(); }
        catch (IOException e) { e.printStackTrace(); }
    }

    // =========================================================================
    //  HELPERS
    // =========================================================================

    private String statutClass(String s) {
        return switch (s == null ? "" : s.toLowerCase()) {
            case "confirmee", "disponible", "paye" -> "badge-success";
            case "annulee", "hors_service"         -> "badge-danger";
            case "en_attente", "partiel"            -> "badge-warning";
            default                                -> "badge-info";
        };
    }

    private Double toDouble(String s) {
        try { return s == null || s.isBlank() ? null : Double.parseDouble(s.replace(",", ".")); }
        catch (NumberFormatException e) { return null; }
    }

    private Integer toChambres(String val) {
        if (val == null || val.equals("Toutes")) return null;
        try { return Integer.parseInt(val.replace("+", "")); }
        catch (NumberFormatException e) { return null; }
    }

    private String toTri(String label) {
        return switch (label == null ? "" : label) {
            case "Prix croissant"   -> "prix_asc";
            case "Prix decroissant" -> "prix_desc";
            case "Meilleures notes" -> "note";
            default                 -> "recent";
        };
    }
}
