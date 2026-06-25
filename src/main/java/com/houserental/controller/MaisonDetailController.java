package com.houserental.controller;

import com.houserental.MainApp;
import com.houserental.dao.AvisDAO;
import com.houserental.dao.LocationDAO;
import com.houserental.model.*;
import com.houserental.service.PdfService;
import com.houserental.service.ReservationService;
import com.houserental.service.TarificationService;
import com.houserental.util.*;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

/**
 * MaisonDetailController â€” dÃ©tail complet avec calendrier, avis, rÃ©servation.
 */
public class MaisonDetailController {

    // â”€â”€â”€ Infos maison â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @FXML private Label     lblAdresse;
    @FXML private Label     lblVille;
    @FXML private Label     lblPrix;
    @FXML private Label     lblChambres;
    @FXML private Label     lblSurface;
    @FXML private Label     lblSdb;
    @FXML private Label     lblStatut;
    @FXML private Label     lblNote;
    @FXML private Label     lblEquipements;
    @FXML private Label     lblRegles;
    @FXML private TextArea  txtDescription;
    @FXML private ImageView imgPrincipale;
    @FXML private HBox      galerieBox;

    // â”€â”€â”€ RÃ©servation â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;
    @FXML private Label      lblMontantTotal;
    @FXML private Button     btnReserver;

    // â”€â”€â”€ Calendrier disponibilitÃ©s â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @FXML private GridPane   calendrierGrid;
    @FXML private Label      lblCalendrierMois;
    @FXML private Button     btnMoisPrecedent;
    @FXML private Button     btnMoisSuivant;

    // â”€â”€â”€ Avis â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @FXML private VBox       vboxAvis;
    @FXML private Spinner<Integer> spinnerNote;
    @FXML private TextArea   txtCommentaire;
    @FXML private Button     btnSoumettre;

    private Maison maison;
    private YearMonth currentMonth = YearMonth.now();
    private List<LocalDate[]> reservedRanges;

    private final ReservationService service    = ReservationService.getInstance();
    private final TarificationService tarificationService = TarificationService.getInstance();
    private final LocationDAO        locationDAO = LocationDAO.getInstance();
    private final AvisDAO            avisDAO     = AvisDAO.getInstance();

    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    @FXML
    public void initialize() {
        // Dates par dÃ©faut
        dateDebut.setValue(LocalDate.now());
        dateFin.setValue(LocalDate.now().plusDays(30));
        dateDebut.setOnAction(e -> updateMontant());
        dateFin.setOnAction(e -> updateMontant());

        // Interdire les dates passÃ©es
        dateDebut.setDayCellFactory(pk -> new DateCell() {
            @Override public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });
        dateFin.setDayCellFactory(pk -> new DateCell() {
            @Override public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now().plusDays(1)));
            }
        });

        // Note spinner (1â€“5)
        if (spinnerNote != null) {
            spinnerNote.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 5));
        }
    }

    public void setMaison(Maison m) {
        this.maison = m;
        reservedRanges = locationDAO.getReservedRanges(m.getId());
        populateUI();
        updateMontant();
        buildCalendar();
        loadAvis();
        checkAvisEligibility();
    }

    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    //  UI population
    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    private void populateUI() {
        lblAdresse.setText(maison.getAdresse());
        if (lblVille != null)
            lblVille.setText(maison.getVille() != null ? maison.getVille() : "");
        lblPrix.setText(String.format("%,.0f MAD / mois", maison.getPrix()));
        lblChambres.setText(maison.getChambres() + " chambre(s)");
        lblSurface.setText((int) maison.getSurface() + " m\u00b2");
        if (lblSdb != null)
            lblSdb.setText(maison.getSallesDeBain() + " SDB");

        lblStatut.setText(maison.getStatut().toUpperCase());
        lblStatut.getStyleClass().add(
            "disponible".equalsIgnoreCase(maison.getStatut()) ? "badge-success" : "badge-warning"
        );

        if (lblNote != null) {
            if (maison.getNbAvis() > 0)
                lblNote.setText(String.format("Note %.1f  (%d avis)", maison.getNoteMoyenne(), maison.getNbAvis()));
            else
                lblNote.setText("Pas encore d'avis");
        }

        // Ã‰quipements
        if (lblEquipements != null) {
            StringBuilder eq = new StringBuilder();
            if (maison.isWifi())         eq.append("WiFi  ");
            if (maison.isPiscine())      eq.append("Piscine  ");
            if (maison.isParking())      eq.append("Parking  ");
            if (maison.isClimatisation())eq.append("Climatisation  ");
            if (maison.isTv())           eq.append("TV  ");
            if (maison.isCuisine())      eq.append("Cuisine  ");
            if (maison.isBalcon())       eq.append("Balcon  ");
            if (maison.isAscenseur())    eq.append("Ascenseur");
            lblEquipements.setText(eq.length() > 0 ? eq.toString().trim() : "-");
        }

        // RÃ¨gles
        if (lblRegles != null) {
            StringBuilder regles = new StringBuilder();
            if (maison.isNonFumeur())        regles.append("Non-fumeur  ");
            if (maison.isAnimauxInterdits()) regles.append("Sans animaux  ");
            if (maison.isPasDeFete())        regles.append("Pas de f\u00eate");
            lblRegles.setText(regles.length() > 0 ? regles.toString().trim() : "Aucune restriction");
        }

        txtDescription.setText(maison.getDescription() != null ? maison.getDescription() : "Aucune description.");
        txtDescription.setEditable(false);

        ImageUtil.setImage(imgPrincipale, maison.getImagePrincipale(), 530, 290);

        // Galerie
        galerieBox.getChildren().clear();
        if (maison.getImages() != null && !maison.getImages().isEmpty()) {
            for (String imgPath : maison.getImages().split("\\|")) {
                if (!imgPath.isBlank()) {
                    ImageView thumb = new ImageView();
                    ImageUtil.setImage(thumb, imgPath, 95, 65);
                    thumb.setStyle("-fx-cursor: hand; -fx-effect: dropshadow(gaussian,rgba(0,0,0,0.15),5,0,0,2);");
                    thumb.setOnMouseClicked(e -> ImageUtil.setImage(imgPrincipale, imgPath, 530, 290));
                    galerieBox.getChildren().add(thumb);
                }
            }
        }
    }

    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    //  Calendrier des disponibilitÃ©s
    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    private void buildCalendar() {
        if (calendrierGrid == null) return;
        calendrierGrid.getChildren().clear();
        calendrierGrid.getColumnConstraints().clear();
        calendrierGrid.getRowConstraints().clear();

        // Colonnes Ã©gales pour 7 jours
        for (int i = 0; i < 7; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / 7);
            calendrierGrid.getColumnConstraints().add(cc);
        }

        if (lblCalendrierMois != null)
            lblCalendrierMois.setText(
                currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH).toUpperCase()
                + " " + currentMonth.getYear()
            );

        // En-tÃªtes jours
        String[] jours = {"Lun","Mar","Mer","Jeu","Ven","Sam","Dim"};
        for (int i = 0; i < 7; i++) {
            Label lbl = new Label(jours[i]);
            lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: #888; -fx-alignment: center;");
            lbl.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(lbl, Priority.ALWAYS);
            calendrierGrid.add(lbl, i, 0);
        }

        LocalDate firstDay = currentMonth.atDay(1);
        int startCol = firstDay.getDayOfWeek().getValue() - 1; // 0=Lundi
        int daysInMonth = currentMonth.lengthOfMonth();
        int col = startCol;
        int row = 1;

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentMonth.atDay(day);
            String style  = getCellStyle(date);

            Label cell = new Label(String.valueOf(day));
            cell.setMaxWidth(Double.MAX_VALUE);
            cell.setMaxHeight(Double.MAX_VALUE);
            cell.setAlignment(Pos.CENTER);
            cell.setPadding(new Insets(4));
            cell.setStyle(style);
            cell.setTooltip(new Tooltip(getCellTooltip(date)));

            calendrierGrid.add(cell, col, row);
            col++;
            if (col == 7) { col = 0; row++; }
        }
    }

    private String getCellStyle(LocalDate date) {
        String base = "-fx-border-radius: 4; -fx-background-radius: 4; -fx-font-size: 11px; -fx-min-height: 30px; -fx-alignment: center;";
        if (date.isBefore(LocalDate.now()))
            return base + "-fx-text-fill: #ccc;";
        if (isReserved(date))
            return base + "-fx-background-color: #fde8e8; -fx-text-fill: #e74c3c; -fx-font-weight: bold;";
        if (date.equals(LocalDate.now()))
            return base + "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;";
        return base + "-fx-background-color: #e8fde8; -fx-text-fill: #27ae60;";
    }

    private String getCellTooltip(LocalDate date) {
        if (isReserved(date)) return "R\u00e9serv\u00e9";
        if (date.isBefore(LocalDate.now())) return "Pass\u00e9";
        return "Disponible";
    }

    private boolean isReserved(LocalDate date) {
        if (reservedRanges == null) return false;
        for (LocalDate[] range : reservedRanges) {
            if (!date.isBefore(range[0]) && date.isBefore(range[1])) return true;
        }
        return false;
    }

    @FXML private void handleMoisPrecedent() {
        currentMonth = currentMonth.minusMonths(1);
        buildCalendar();
    }

    @FXML private void handleMoisSuivant() {
        currentMonth = currentMonth.plusMonths(1);
        buildCalendar();
    }

    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    //  RÃ©servation
    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    private void updateMontant() {
        if (dateDebut.getValue() == null || dateFin.getValue() == null || maison == null) return;
        LocalDate debut = dateDebut.getValue();
        LocalDate fin   = dateFin.getValue();
        if (fin.isAfter(debut)) {
            long jours = ChronoUnit.DAYS.between(debut, fin);
            double normal = tarificationService.calculerMontantNormal(maison, debut, fin);
            double total = tarificationService.calculerMontantSaisonnier(maison, debut, fin);
            lblMontantTotal.setText(String.format("Prix normal : %,.0f MAD | Prix saisonnier : %,.0f MAD  (%d jours)", normal, total, jours));
            lblMontantTotal.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 14px;");
        } else {
            lblMontantTotal.setText("La date de fin doit \u00eatre apr\u00e8s la date de d\u00e9but.");
            lblMontantTotal.setStyle("-fx-text-fill: #e74c3c;");
        }
    }

    @FXML
    private void handleReserver() {
        LocalDate debut = dateDebut.getValue();
        LocalDate fin   = dateFin.getValue();
        if (debut == null || fin == null) {
            AlertUtil.showWarning("Dates manquantes", "Veuillez renseigner les deux dates."); return;
        }
        if (!fin.isAfter(debut)) {
            AlertUtil.showWarning("Dates invalides", "La date de fin doit \u00eatre apr\u00e8s la date de d\u00e9but."); return;
        }

        double montant = tarificationService.calculerMontantSaisonnier(maison, debut, fin);
        long jours = ChronoUnit.DAYS.between(debut, fin);

        if (!AlertUtil.showConfirm("Confirmer la r\u00e9servation",
            String.format("Maison : %s\nDu %s au %s (%d jours)\nMontant estim\u00e9 : %,.0f MAD",
                maison.getAdresse(), debut, fin, jours, montant))) return;

        int userId = SessionManager.getInstance().getCurrentUser().getId();
        ReservationService.Result result = service.reserver(maison.getId(), userId, debut, fin);

        if (result.isSuccess()) {
            AlertUtil.showInfo("R\u00e9servation cr\u00e9\u00e9e", result.getMessage());
            reservedRanges = locationDAO.getReservedRanges(maison.getId());
            buildCalendar();
            Location loc = locationDAO.findById(result.getIdLocation());
            if (loc != null) {
                PaymentDialogUtil.showPaymentDialog(btnReserver.getScene().getWindow(), loc);
            }
        } else {
            AlertUtil.showError("R\u00e9servation impossible", result.getMessage());
        }
    }

    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    //  Avis
    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    private void loadAvis() {
        if (vboxAvis == null) return;
        vboxAvis.getChildren().clear();
        List<Avis> avisList = avisDAO.findByMaison(maison.getId());

        if (avisList.isEmpty()) {
            Label empty = new Label("Aucun avis pour l'instant. Soyez le premier !");
            empty.setStyle("-fx-text-fill: #aaa; -fx-padding: 10px;");
            vboxAvis.getChildren().add(empty);
            return;
        }

        for (Avis avis : avisList) {
            vboxAvis.getChildren().add(createAvisCard(avis));
        }
    }

    private VBox createAvisCard(Avis avis) {
        VBox card = new VBox(4);
        card.getStyleClass().add("avis-card");
        card.setPadding(new Insets(12, 14, 12, 14));

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);
        Label nom  = new Label(avis.getNomUtilisateur() != null ? avis.getNomUtilisateur() : "Anonyme");
        nom.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        Label note = new Label(avis.getEtoiles());
        note.setStyle("-fx-text-fill: #f39c12; -fx-font-size: 15px;");
        Label date = new Label(avis.getDateAvis() != null ? avis.getDateAvis().format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
        date.setStyle("-fx-text-fill: #aaa; -fx-font-size: 11px;");
        HBox spacer = new HBox(); HBox.setHgrow(spacer, Priority.ALWAYS);
        top.getChildren().addAll(nom, note, spacer, date);

        Label commentaire = new Label(avis.getCommentaire() != null ? avis.getCommentaire() : "");
        commentaire.setWrapText(true);
        commentaire.setStyle("-fx-font-size: 12px; -fx-text-fill: #555;");

        card.getChildren().addAll(top, commentaire);
        return card;
    }

    private void checkAvisEligibility() {
        if (spinnerNote == null || txtCommentaire == null || btnSoumettre == null) return;
        Utilisateur user = SessionManager.getInstance().getCurrentUser();
        // Peut noter seulement si a dÃ©jÃ  louÃ© et n'a pas encore notÃ©
        boolean hasRented = !locationDAO.findByUtilisateur(user.getId()).stream()
            .filter(l -> l.getIdMaison() == maison.getId() && !"annul\u00e9e".equalsIgnoreCase(l.getStatut()))
            .toList().isEmpty();
        boolean hasReviewed = avisDAO.hasAlreadyReviewed(maison.getId(), user.getId());

        btnSoumettre.setDisable(!hasRented || hasReviewed);
        if (hasReviewed)
            btnSoumettre.setText("Vous avez d\u00e9j\u00e0 not\u00e9 cette maison");
        else if (!hasRented)
            btnSoumettre.setText("R\u00e9servez d'abord pour laisser un avis");
    }

    @FXML
    private void handleSoumettreAvis() {
        int note = spinnerNote.getValue();
        String commentaire = txtCommentaire.getText().trim();
        if (commentaire.isEmpty()) {
            AlertUtil.showWarning("Avis incomplet", "Veuillez \u00e9crire un commentaire."); return;
        }
        int userId = SessionManager.getInstance().getCurrentUser().getId();
        Avis avis = new Avis(0, maison.getId(), userId, note, commentaire, LocalDate.now());
        if (avisDAO.insert(avis)) {
            AlertUtil.showInfo("Merci", "Votre avis a \u00e9t\u00e9 publi\u00e9.");
            txtCommentaire.clear();
            loadAvis();
            checkAvisEligibility();
        } else {
            AlertUtil.showError("Erreur", "Impossible de publier l'avis.");
        }
    }

    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    //  PDF
    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    @FXML
    private void handleGenererContrat() {
        // Trouver la derniÃ¨re rÃ©servation confirmÃ©e pour cette maison
        int userId = SessionManager.getInstance().getCurrentUser().getId();
        var reservations = locationDAO.findByUtilisateur(userId).stream()
            .filter(l -> l.getIdMaison() == maison.getId() && "confirm\u00e9e".equalsIgnoreCase(l.getStatut()))
            .toList();

        if (reservations.isEmpty()) {
            AlertUtil.showWarning("Aucune r\u00e9servation",
                "Vous n'avez pas de rÃ©servation confirmÃ©e pour cette maison."); return;
        }
        Location loc = reservations.get(0);

        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Choisir le dossier de sauvegarde");
        File dir = chooser.showDialog(btnReserver.getScene().getWindow());
        if (dir == null) return;

        try {
            String path = PdfService.getInstance().genererContrat(loc, dir.getAbsolutePath());
            AlertUtil.showInfo("Contrat g\u00e9n\u00e9r\u00e9",
                "Contrat sauvegard\u00e9 dans :\n" + path + "\n\nOuverture en cours...");
            openFile(path);
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Erreur PDF", "Impossible de g\u00e9n\u00e9rer le contrat : " + e.getMessage());
        }
    }

    private void openFile(String path) {
        try {
            java.awt.Desktop.getDesktop().open(new File(path));
        } catch (Exception ignored) {}
    }

    @FXML
    private void handleClose() {
        ((Stage) btnReserver.getScene().getWindow()).close();
    }
}
