package com.houserental.model;

import javafx.beans.property.*;

/**
 * Modèle Utilisateur — version Pro.
 * Rôles : admin | proprietaire | locataire (user)
 */
public class Utilisateur {

    private final IntegerProperty id          = new SimpleIntegerProperty();
    private final StringProperty  nom         = new SimpleStringProperty();
    private final StringProperty  prenom      = new SimpleStringProperty();
    private final StringProperty  email       = new SimpleStringProperty();
    private final StringProperty  motDePasse  = new SimpleStringProperty();
    private final StringProperty  role        = new SimpleStringProperty("locataire");
    private final StringProperty  telephone   = new SimpleStringProperty();
    private final StringProperty  avatar      = new SimpleStringProperty();
    private final StringProperty  statutCompte = new SimpleStringProperty("Actif");
    private final BooleanProperty actif       = new SimpleBooleanProperty(true);

    // ─── Constructeurs ───────────────────────────────────────────────────────

    public Utilisateur() {}

    public Utilisateur(int id, String nom, String prenom, String email,
                       String motDePasse, String role) {
        this.id.set(id);
        this.nom.set(nom);
        this.prenom.set(prenom);
        this.email.set(email);
        this.motDePasse.set(motDePasse);
        this.role.set(role);
    }

    // ─── Properties ──────────────────────────────────────────────────────────

    public int getId()                          { return id.get(); }
    public void setId(int v)                    { id.set(v); }
    public IntegerProperty idProperty()         { return id; }

    public String getNom()                      { return nom.get(); }
    public void setNom(String v)                { nom.set(v); }
    public StringProperty nomProperty()         { return nom; }

    public String getPrenom()                   { return prenom.get(); }
    public void setPrenom(String v)             { prenom.set(v); }
    public StringProperty prenomProperty()      { return prenom; }

    public String getEmail()                    { return email.get(); }
    public void setEmail(String v)              { email.set(v); }
    public StringProperty emailProperty()       { return email; }

    public String getMotDePasse()               { return motDePasse.get(); }
    public void setMotDePasse(String v)         { motDePasse.set(v); }
    public StringProperty motDePasseProperty()  { return motDePasse; }

    public String getRole()                     { return role.get(); }
    public void setRole(String v)               { role.set(v); }
    public StringProperty roleProperty()        { return role; }

    public String getTelephone()                { return telephone.get(); }
    public void setTelephone(String v)          { telephone.set(v); }
    public StringProperty telephoneProperty()   { return telephone; }

    public String getAvatar()                   { return avatar.get(); }
    public void setAvatar(String v)             { avatar.set(v); }
    public StringProperty avatarProperty()      { return avatar; }

    public String getStatutCompte()             { return statutCompte.get(); }
    public void setStatutCompte(String v)       { statutCompte.set(v == null || v.isBlank() ? "Actif" : v); }
    public StringProperty statutCompteProperty(){ return statutCompte; }

    public boolean isActif()                    { return actif.get(); }
    public void setActif(boolean v)             { actif.set(v); }
    public BooleanProperty actifProperty()      { return actif; }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    public String getNomComplet()               { return getPrenom() + " " + getNom(); }

    public boolean isAdmin()                    { return "admin".equalsIgnoreCase(getRole()); }
    public boolean isProprietaire()             { return "proprietaire".equalsIgnoreCase(getRole()); }
    public boolean isLocataire()                { return "locataire".equalsIgnoreCase(getRole()) || "user".equalsIgnoreCase(getRole()); }

    @Override
    public String toString() {
        return getNomComplet() + " <" + getEmail() + ">";
    }
}
