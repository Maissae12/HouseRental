package com.houserental.util;

import com.houserental.model.Utilisateur;

/**
 * SessionManager — Singleton stockant l'utilisateur connecté.
 */
public class SessionManager {

    private static SessionManager instance;
    private Utilisateur currentUser;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public Utilisateur getCurrentUser() { return currentUser; }
    public void setCurrentUser(Utilisateur user) { this.currentUser = user; }
    public boolean isLoggedIn()  { return currentUser != null; }
    public boolean isAdmin()     { return currentUser != null && currentUser.isAdmin(); }
    public boolean isProprietaire() { return currentUser != null && currentUser.isProprietaire(); }
    public void logout()         { currentUser = null; }
}
