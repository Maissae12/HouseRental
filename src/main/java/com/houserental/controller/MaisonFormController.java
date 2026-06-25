package com.houserental.controller;

import com.houserental.dao.MaisonDAO;
import com.houserental.model.Maison;
import com.houserental.util.AlertUtil;
import com.houserental.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * MaisonFormController — formulaire d'ajout/modification avec tous les nouveaux champs.
 */
public class MaisonFormController {

    // ─── Champs de base ───────────────────────────────────────────────────────
    @FXML private TextField  fieldAdresse;
    @FXML private TextField  fieldVille;
    @FXML private TextField  fieldSurface;
    @FXML private TextField  fieldChambres;
    @FXML private TextField  fieldSallesDeBain;
    @FXML private TextField  fieldPrix;
    @FXML private TextArea   fieldDescription;
    @FXML private ComboBox<String> comboStatut;

    // ─── Localisation GPS ────────────────────────────────────────────────────
    @FXML private TextField  fieldLatitude;
    @FXML private TextField  fieldLongitude;

    // ─── Équipements ─────────────────────────────────────────────────────────
    @FXML private CheckBox   cbWifi;
    @FXML private CheckBox   cbPiscine;
    @FXML private CheckBox   cbParking;
    @FXML private CheckBox   cbClim;
    @FXML private CheckBox   cbTv;
    @FXML private CheckBox   cbCuisine;
    @FXML private CheckBox   cbBalcon;
    @FXML private CheckBox   cbAscenseur;

    // ─── Règles ──────────────────────────────────────────────────────────────
    @FXML private CheckBox   cbNonFumeur;
    @FXML private CheckBox   cbAnimauxInterdits;
    @FXML private CheckBox   cbPasDeFete;

    // ─── Images ──────────────────────────────────────────────────────────────
    @FXML private ImageView  imgPrincipale;
    @FXML private Label      lblImagePrincipale;
    @FXML private Label      lblGalerie;
    @FXML private ListView<String> listGalerie;
    @FXML private Button     btnSave;

    private Maison maison;
    private String imagePrincipalePath = "";
    private final List<String> galerieImages = new ArrayList<>();
    private final MaisonDAO maisonDAO = MaisonDAO.getInstance();

    @FXML
    public void initialize() {
        comboStatut.setItems(FXCollections.observableArrayList(
            "disponible", "occupée", "maintenance", "hors_service"
        ));
        comboStatut.setValue("disponible");
    }

    public void setMaison(Maison m) {
        this.maison = m;
        if (m == null) return;

        fieldAdresse.setText(m.getAdresse());
        if (fieldVille != null)        fieldVille.setText(m.getVille() != null ? m.getVille() : "");
        fieldSurface.setText(String.valueOf(m.getSurface()));
        fieldChambres.setText(String.valueOf(m.getChambres()));
        if (fieldSallesDeBain != null) fieldSallesDeBain.setText(String.valueOf(m.getSallesDeBain()));
        fieldPrix.setText(String.valueOf(m.getPrix()));
        fieldDescription.setText(m.getDescription() != null ? m.getDescription() : "");
        comboStatut.setValue(m.getStatut());

        if (fieldLatitude  != null) fieldLatitude.setText(String.valueOf(m.getLatitude()));
        if (fieldLongitude != null) fieldLongitude.setText(String.valueOf(m.getLongitude()));

        // Équipements
        if (cbWifi   != null) cbWifi.setSelected(m.isWifi());
        if (cbPiscine!= null) cbPiscine.setSelected(m.isPiscine());
        if (cbParking!= null) cbParking.setSelected(m.isParking());
        if (cbClim   != null) cbClim.setSelected(m.isClimatisation());
        if (cbTv     != null) cbTv.setSelected(m.isTv());
        if (cbCuisine!= null) cbCuisine.setSelected(m.isCuisine());
        if (cbBalcon != null) cbBalcon.setSelected(m.isBalcon());
        if (cbAscenseur != null) cbAscenseur.setSelected(m.isAscenseur());

        // Règles
        if (cbNonFumeur        != null) cbNonFumeur.setSelected(m.isNonFumeur());
        if (cbAnimauxInterdits != null) cbAnimauxInterdits.setSelected(m.isAnimauxInterdits());
        if (cbPasDeFete        != null) cbPasDeFete.setSelected(m.isPasDeFete());

        // Images
        imagePrincipalePath = m.getImagePrincipale() != null ? m.getImagePrincipale() : "";
        if (!imagePrincipalePath.isEmpty()) {
            loadImagePreview(imagePrincipalePath);
            if (lblImagePrincipale != null) lblImagePrincipale.setText("📷 " + new File(imagePrincipalePath).getName());
        }

        if (m.getImages() != null && !m.getImages().isEmpty()) {
            galerieImages.addAll(Arrays.asList(m.getImages().split("\\|")));
            updateGalerieList();
        }
    }

    // ─── Images ──────────────────────────────────────────────────────────────

    @FXML
    private void handleChooseImagePrincipale() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Image principale");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Images", "*.png","*.jpg","*.jpeg","*.gif","*.webp"));
        File file = chooser.showOpenDialog(btnSave.getScene().getWindow());
        if (file != null) {
            imagePrincipalePath = file.getAbsolutePath();
            loadImagePreview(imagePrincipalePath);
            if (lblImagePrincipale != null) lblImagePrincipale.setText("📷 " + file.getName());
        }
    }

    @FXML
    private void handleAddGalerieImages() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Ajouter des photos");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Images", "*.png","*.jpg","*.jpeg","*.gif","*.webp"));
        List<File> files = chooser.showOpenMultipleDialog(btnSave.getScene().getWindow());
        if (files != null) {
            files.stream()
                .map(File::getAbsolutePath)
                .filter(p -> !galerieImages.contains(p))
                .forEach(galerieImages::add);
            updateGalerieList();
        }
    }

    @FXML
    private void handleRemoveSelectedGalerie() {
        int idx = listGalerie.getSelectionModel().getSelectedIndex();
        if (idx >= 0) { galerieImages.remove(idx); updateGalerieList(); }
    }

    private void updateGalerieList() {
        if (listGalerie == null) return;
        listGalerie.setItems(FXCollections.observableArrayList(
            galerieImages.stream().map(p -> new File(p).getName()).collect(Collectors.toList())));
        if (lblGalerie != null) lblGalerie.setText("🖼️ " + galerieImages.size() + " photo(s)");
    }

    private void loadImagePreview(String path) {
        if (imgPrincipale == null) return;
        try {
            File f = new File(path);
            if (f.exists()) imgPrincipale.setImage(new Image(f.toURI().toString()));
        } catch (Exception e) { System.err.println("[MaisonForm] Image: " + path); }
    }

    // ─── Sauvegarde ──────────────────────────────────────────────────────────

    @FXML
    private void handleSave() {
        if (!validate()) return;

        Maison m = maison != null ? maison : new Maison();
        m.setAdresse(fieldAdresse.getText().trim());
        m.setVille(fieldVille != null ? fieldVille.getText().trim() : "");
        m.setSurface(parseDouble(fieldSurface.getText()));
        m.setChambres(parseInt(fieldChambres.getText()));
        m.setSallesDeBain(fieldSallesDeBain != null ? parseInt(fieldSallesDeBain.getText()) : 1);
        m.setPrix(parseDouble(fieldPrix.getText()));
        m.setDescription(fieldDescription.getText().trim());
        m.setStatut(comboStatut.getValue());
        m.setImagePrincipale(imagePrincipalePath);
        m.setImages(String.join("|", galerieImages));

        // GPS
        if (fieldLatitude != null && !fieldLatitude.getText().isBlank())
            try { m.setLatitude(Double.parseDouble(fieldLatitude.getText())); } catch (Exception ignored) {}
        if (fieldLongitude != null && !fieldLongitude.getText().isBlank())
            try { m.setLongitude(Double.parseDouble(fieldLongitude.getText())); } catch (Exception ignored) {}

        // Équipements
        if (cbWifi    != null) m.setWifi(cbWifi.isSelected());
        if (cbPiscine != null) m.setPiscine(cbPiscine.isSelected());
        if (cbParking != null) m.setParking(cbParking.isSelected());
        if (cbClim    != null) m.setClimatisation(cbClim.isSelected());
        if (cbTv      != null) m.setTv(cbTv.isSelected());
        if (cbCuisine != null) m.setCuisine(cbCuisine.isSelected());
        if (cbBalcon  != null) m.setBalcon(cbBalcon.isSelected());
        if (cbAscenseur != null) m.setAscenseur(cbAscenseur.isSelected());

        // Règles
        if (cbNonFumeur        != null) m.setNonFumeur(cbNonFumeur.isSelected());
        if (cbAnimauxInterdits != null) m.setAnimauxInterdits(cbAnimauxInterdits.isSelected());
        if (cbPasDeFete        != null) m.setPasDeFete(cbPasDeFete.isSelected());

        // Propriétaire = utilisateur connecté si pas encore défini
        if (m.getIdProprietaire() == 0 && SessionManager.getInstance().getCurrentUser() != null)
            m.setIdProprietaire(SessionManager.getInstance().getCurrentUser().getId());

        boolean ok = maison == null ? maisonDAO.insert(m) : maisonDAO.update(m);
        if (ok) {
            AlertUtil.showInfo("Succès ✅", maison == null ? "Maison ajoutée !" : "Maison mise à jour !");
            closeDialog();
        } else {
            AlertUtil.showError("Erreur", "Impossible de sauvegarder.");
        }
    }

    @FXML private void handleCancel() { closeDialog(); }

    // ─── Validation ──────────────────────────────────────────────────────────

    private boolean validate() {
        if (fieldAdresse.getText().trim().isEmpty()) {
            AlertUtil.showWarning("Champ obligatoire", "L'adresse est obligatoire."); return false;
        }
        try { Double.parseDouble(fieldSurface.getText().trim()); }
        catch (NumberFormatException e) { AlertUtil.showWarning("Validation", "Surface invalide."); return false; }
        try { Integer.parseInt(fieldChambres.getText().trim()); }
        catch (NumberFormatException e) { AlertUtil.showWarning("Validation", "Chambres invalide."); return false; }
        try { Double.parseDouble(fieldPrix.getText().trim()); }
        catch (NumberFormatException e) { AlertUtil.showWarning("Validation", "Prix invalide."); return false; }
        return true;
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private double parseDouble(String s) { try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0; } }
    private int    parseInt(String s)    { try { return Integer.parseInt(s.trim()); }   catch (Exception e) { return 0; } }
    private void   closeDialog()         { ((Stage) btnSave.getScene().getWindow()).close(); }
}
