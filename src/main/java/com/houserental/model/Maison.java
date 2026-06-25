package com.houserental.model;

import javafx.beans.property.*;

/**
 * Modèle Maison — version Pro avec équipements, règles, ville, latitude/longitude.
 * Chaque champ est exposé en JavaFX Property pour un binding facile dans les TableViews.
 */
public class Maison {

    // ─── Identité ────────────────────────────────────────────────────────────
    private final IntegerProperty id              = new SimpleIntegerProperty();
    private final StringProperty  adresse         = new SimpleStringProperty();
    private final StringProperty  ville           = new SimpleStringProperty();
    private final DoubleProperty  surface         = new SimpleDoubleProperty();
    private final IntegerProperty chambres        = new SimpleIntegerProperty();
    private final IntegerProperty sallesDeBain    = new SimpleIntegerProperty();
    private final DoubleProperty  prix            = new SimpleDoubleProperty();
    private final StringProperty  typeMaison      = new SimpleStringProperty("maison");
    private final StringProperty  zoneGeographique= new SimpleStringProperty("urbain");

    // ─── Statut & Description ────────────────────────────────────────────────
    private final StringProperty  statut          = new SimpleStringProperty("disponible");
    private final StringProperty  description     = new SimpleStringProperty();

    // ─── Médias ──────────────────────────────────────────────────────────────
    private final StringProperty  imagePrincipale = new SimpleStringProperty();
    private final StringProperty  images          = new SimpleStringProperty();

    // ─── Localisation GPS ────────────────────────────────────────────────────
    private final DoubleProperty  latitude        = new SimpleDoubleProperty();
    private final DoubleProperty  longitude       = new SimpleDoubleProperty();

    // ─── Équipements (booleans) ───────────────────────────────────────────────
    private final BooleanProperty wifi            = new SimpleBooleanProperty();
    private final BooleanProperty piscine         = new SimpleBooleanProperty();
    private final BooleanProperty parking         = new SimpleBooleanProperty();
    private final BooleanProperty climatisation   = new SimpleBooleanProperty();
    private final BooleanProperty tv              = new SimpleBooleanProperty();
    private final BooleanProperty cuisine         = new SimpleBooleanProperty();
    private final BooleanProperty balcon          = new SimpleBooleanProperty();
    private final BooleanProperty ascenseur       = new SimpleBooleanProperty();

    // ─── Règles maison ────────────────────────────────────────────────────────
    private final BooleanProperty nonFumeur       = new SimpleBooleanProperty();
    private final BooleanProperty animauxInterdits= new SimpleBooleanProperty();
    private final BooleanProperty pasDeFete       = new SimpleBooleanProperty();

    // ─── Statistiques agrégées (calculées à la lecture) ──────────────────────
    private final DoubleProperty  noteMoyenne     = new SimpleDoubleProperty();
    private final IntegerProperty nbAvis          = new SimpleIntegerProperty();

    // ─── ID propriétaire ─────────────────────────────────────────────────────
    private final IntegerProperty idProprietaire  = new SimpleIntegerProperty();

    // ─────────────────────────────────────────────────────────────────────────
    // Constructeurs
    // ─────────────────────────────────────────────────────────────────────────

    public Maison() {}

    /** Constructeur minimal pour compatibilité avec l'ancienne base. */
    public Maison(int id, String adresse, double surface, int chambres, double prix,
                  String statut, String description, String imagePrincipale, String images) {
        this.id.set(id);
        this.adresse.set(adresse);
        this.surface.set(surface);
        this.chambres.set(chambres);
        this.prix.set(prix);
        this.statut.set(statut);
        this.description.set(description);
        this.imagePrincipale.set(imagePrincipale);
        this.images.set(images);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Getters / Setters / Properties
    // ─────────────────────────────────────────────────────────────────────────

    public int getId()                    { return id.get(); }
    public void setId(int v)              { id.set(v); }
    public IntegerProperty idProperty()   { return id; }

    public String getAdresse()            { return adresse.get(); }
    public void setAdresse(String v)      { adresse.set(v); }
    public StringProperty adresseProperty(){ return adresse; }

    public String getVille()              { return ville.get(); }
    public void setVille(String v)        { ville.set(v); }
    public StringProperty villeProperty() { return ville; }

    public double getSurface()            { return surface.get(); }
    public void setSurface(double v)      { surface.set(v); }
    public DoubleProperty surfaceProperty(){ return surface; }

    public int getChambres()              { return chambres.get(); }
    public void setChambres(int v)        { chambres.set(v); }
    public IntegerProperty chambresProperty(){ return chambres; }

    public int getSallesDeBain()          { return sallesDeBain.get(); }
    public void setSallesDeBain(int v)    { sallesDeBain.set(v); }
    public IntegerProperty sallesDeBainProperty(){ return sallesDeBain; }

    public double getPrix()               { return prix.get(); }
    public void setPrix(double v)         { prix.set(v); }
    public DoubleProperty prixProperty()  { return prix; }

    public String getTypeMaison()         { return typeMaison.get(); }
    public void setTypeMaison(String v)   { typeMaison.set(v); }
    public StringProperty typeMaisonProperty(){ return typeMaison; }

    public String getZoneGeographique()   { return zoneGeographique.get(); }
    public void setZoneGeographique(String v){ zoneGeographique.set(v); }
    public StringProperty zoneGeographiqueProperty(){ return zoneGeographique; }

    public String getStatut()             { return statut.get(); }
    public void setStatut(String v)       { statut.set(v); }
    public StringProperty statutProperty(){ return statut; }

    public String getDescription()        { return description.get(); }
    public void setDescription(String v)  { description.set(v); }
    public StringProperty descriptionProperty(){ return description; }

    public String getImagePrincipale()    { return imagePrincipale.get(); }
    public void setImagePrincipale(String v){ imagePrincipale.set(v); }
    public StringProperty imagePrincipaleProperty(){ return imagePrincipale; }

    public String getImages()             { return images.get(); }
    public void setImages(String v)       { images.set(v); }
    public StringProperty imagesProperty(){ return images; }

    public double getLatitude()           { return latitude.get(); }
    public void setLatitude(double v)     { latitude.set(v); }
    public DoubleProperty latitudeProperty(){ return latitude; }

    public double getLongitude()          { return longitude.get(); }
    public void setLongitude(double v)    { longitude.set(v); }
    public DoubleProperty longitudeProperty(){ return longitude; }

    // Équipements
    public boolean isWifi()               { return wifi.get(); }
    public void setWifi(boolean v)        { wifi.set(v); }
    public BooleanProperty wifiProperty() { return wifi; }

    public boolean isPiscine()            { return piscine.get(); }
    public void setPiscine(boolean v)     { piscine.set(v); }
    public BooleanProperty piscineProperty(){ return piscine; }

    public boolean isParking()            { return parking.get(); }
    public void setParking(boolean v)     { parking.set(v); }
    public BooleanProperty parkingProperty(){ return parking; }

    public boolean isClimatisation()      { return climatisation.get(); }
    public void setClimatisation(boolean v){ climatisation.set(v); }
    public BooleanProperty climatisationProperty(){ return climatisation; }

    public boolean isTv()                 { return tv.get(); }
    public void setTv(boolean v)          { tv.set(v); }
    public BooleanProperty tvProperty()   { return tv; }

    public boolean isCuisine()            { return cuisine.get(); }
    public void setCuisine(boolean v)     { cuisine.set(v); }
    public BooleanProperty cuisineProperty(){ return cuisine; }

    public boolean isBalcon()             { return balcon.get(); }
    public void setBalcon(boolean v)      { balcon.set(v); }
    public BooleanProperty balconProperty(){ return balcon; }

    public boolean isAscenseur()          { return ascenseur.get(); }
    public void setAscenseur(boolean v)   { ascenseur.set(v); }
    public BooleanProperty ascenseurProperty(){ return ascenseur; }

    // Règles
    public boolean isNonFumeur()          { return nonFumeur.get(); }
    public void setNonFumeur(boolean v)   { nonFumeur.set(v); }
    public BooleanProperty nonFumeurProperty(){ return nonFumeur; }

    public boolean isAnimauxInterdits()   { return animauxInterdits.get(); }
    public void setAnimauxInterdits(boolean v){ animauxInterdits.set(v); }
    public BooleanProperty animauxInterditProperty(){ return animauxInterdits; }

    public boolean isPasDeFete()          { return pasDeFete.get(); }
    public void setPasDeFete(boolean v)   { pasDeFete.set(v); }
    public BooleanProperty pasDeFeteProperty(){ return pasDeFete; }

    // Stats
    public double getNoteMoyenne()        { return noteMoyenne.get(); }
    public void setNoteMoyenne(double v)  { noteMoyenne.set(v); }
    public DoubleProperty noteMoyenneProperty(){ return noteMoyenne; }

    public int getNbAvis()                { return nbAvis.get(); }
    public void setNbAvis(int v)          { nbAvis.set(v); }
    public IntegerProperty nbAvisProperty(){ return nbAvis; }

    public int getIdProprietaire()        { return idProprietaire.get(); }
    public void setIdProprietaire(int v)  { idProprietaire.set(v); }
    public IntegerProperty idProprietaireProperty(){ return idProprietaire; }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    public boolean isDisponible() {
        return "disponible".equalsIgnoreCase(statut.get());
    }

    /** Résumé des équipements sous forme d'icônes, ex: "📶 🏊 🚗 ❄️" */
    public String getEquipementsIcons() {
        StringBuilder sb = new StringBuilder();
        if (isWifi())         sb.append("📶 ");
        if (isPiscine())      sb.append("🏊 ");
        if (isParking())      sb.append("🚗 ");
        if (isClimatisation())sb.append("❄️ ");
        if (isTv())           sb.append("📺 ");
        if (isCuisine())      sb.append("🍳 ");
        if (isBalcon())       sb.append("🏡 ");
        if (isAscenseur())    sb.append("🛗 ");
        return sb.toString().trim();
    }

    @Override
    public String toString() {
        return "Maison{id=" + getId() + ", adresse='" + getAdresse() + "', prix=" + getPrix() + "}";
    }
}
