package com.houserental.model;

import javafx.beans.property.*;
import java.time.LocalDate;

/**
 * Modèle Avis — système de notation 1-5 étoiles avec commentaire.
 */
public class Avis {

    private final IntegerProperty id            = new SimpleIntegerProperty();
    private final IntegerProperty idMaison      = new SimpleIntegerProperty();
    private final IntegerProperty idUtilisateur = new SimpleIntegerProperty();
    private final IntegerProperty note          = new SimpleIntegerProperty(); // 1 à 5
    private final StringProperty  commentaire   = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dateAvis = new SimpleObjectProperty<>();

    // Champs joints pour affichage
    private final StringProperty  nomUtilisateur = new SimpleStringProperty();
    private final StringProperty  adresseMaison  = new SimpleStringProperty();

    public Avis() {}

    public Avis(int id, int idMaison, int idUtilisateur, int note,
                String commentaire, LocalDate dateAvis) {
        this.id.set(id);
        this.idMaison.set(idMaison);
        this.idUtilisateur.set(idUtilisateur);
        this.note.set(note);
        this.commentaire.set(commentaire);
        this.dateAvis.set(dateAvis);
    }

    public int getId()                          { return id.get(); }
    public void setId(int v)                    { id.set(v); }
    public IntegerProperty idProperty()         { return id; }

    public int getIdMaison()                    { return idMaison.get(); }
    public void setIdMaison(int v)              { idMaison.set(v); }
    public IntegerProperty idMaisonProperty()   { return idMaison; }

    public int getIdUtilisateur()               { return idUtilisateur.get(); }
    public void setIdUtilisateur(int v)         { idUtilisateur.set(v); }
    public IntegerProperty idUtilisateurProperty(){ return idUtilisateur; }

    public int getNote()                        { return note.get(); }
    public void setNote(int v)                  { note.set(v); }
    public IntegerProperty noteProperty()       { return note; }

    public String getCommentaire()              { return commentaire.get(); }
    public void setCommentaire(String v)        { commentaire.set(v); }
    public StringProperty commentaireProperty() { return commentaire; }

    public LocalDate getDateAvis()              { return dateAvis.get(); }
    public void setDateAvis(LocalDate v)        { dateAvis.set(v); }
    public ObjectProperty<LocalDate> dateAvisProperty(){ return dateAvis; }

    public String getNomUtilisateur()           { return nomUtilisateur.get(); }
    public void setNomUtilisateur(String v)     { nomUtilisateur.set(v); }
    public StringProperty nomUtilisateurProperty(){ return nomUtilisateur; }

    public String getAdresseMaison()            { return adresseMaison.get(); }
    public void setAdresseMaison(String v)      { adresseMaison.set(v); }
    public StringProperty adresseMaisonProperty(){ return adresseMaison; }

    /** Retourne les étoiles sous forme de texte, ex: "★★★★☆" */
    public String getEtoiles() {
        int n = getNote();
        return "★".repeat(Math.max(0, n)) + "☆".repeat(Math.max(0, 5 - n));
    }
}
