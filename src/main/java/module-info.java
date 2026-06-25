/**
 * Module HouseRental Pro.
 * 
 * IMPORTANT : iText 5, Apache POI et SQLite sont des modules automatiques
 * (JARs sans module-info). On les déclare avec "requires" pour accéder
 * à leurs packages depuis notre module nommé.
 *
 * Si une erreur "module not found" apparaît sur itextpdf ou poi,
 * vérifiez que les JARs sont bien dans le classpath Maven (mvn dependency:resolve).
 */
module com.houserental {

    /* ── JavaFX ──────────────────────────────────────────── */
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires java.sql;
    requires java.desktop;

    /* ── iText 5 PDF (module automatique) ────────────────── */
    requires itextpdf;

    /* ── Apache POI Excel (modules automatiques) ─────────── */
    requires org.apache.poi.ooxml;
    requires org.apache.poi.poi;

    /* ── Opens pour JavaFX FXML reflection ───────────────── */
    opens com.houserental             to javafx.fxml;
    opens com.houserental.controller  to javafx.fxml;
    opens com.houserental.model       to javafx.base, javafx.fxml;
    opens com.houserental.util        to javafx.fxml;
    opens com.houserental.service     to javafx.fxml;
    opens com.houserental.dao         to javafx.fxml;

    /* ── Exports ──────────────────────────────────────────── */
    exports com.houserental;
    exports com.houserental.controller;
    exports com.houserental.model;
    exports com.houserental.dao;
    exports com.houserental.util;
    exports com.houserental.service;
}
