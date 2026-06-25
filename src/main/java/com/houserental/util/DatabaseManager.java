package com.houserental.util;

import java.sql.*;

/**
 * DatabaseManager — Singleton de gestion de la base SQLite.
 * Gère la création/migration de toutes les tables + données de démo.
 */
public class DatabaseManager {

    private static DatabaseManager instance;
    private static final String DB_URL = "jdbc:sqlite:houserental_pro.db";

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        // Activer les clés étrangères SQLite
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA journal_mode = WAL"); // performances
        }
        return conn;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Initialisation complète de la base
    // ─────────────────────────────────────────────────────────────────────────

    public void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            // ── Table Utilisateur ──────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS utilisateur (
                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom          TEXT    NOT NULL,
                    prenom       TEXT    NOT NULL,
                    email        TEXT    UNIQUE NOT NULL,
                    mot_de_passe TEXT    NOT NULL,
                    role         TEXT    DEFAULT 'locataire',
                    telephone    TEXT,
                    avatar       TEXT,
                    statut_compte TEXT   DEFAULT 'Actif',
                    actif        INTEGER DEFAULT 1,
                    date_creation TEXT   DEFAULT (datetime('now'))
                )
            """);

            // ── Table Maison ───────────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS maison (
                    id                INTEGER PRIMARY KEY AUTOINCREMENT,
                    adresse           TEXT    NOT NULL,
                    ville             TEXT    DEFAULT '',
                    surface           REAL    NOT NULL,
                    chambres          INTEGER NOT NULL,
                    salles_de_bain    INTEGER DEFAULT 1,
                    prix              REAL    NOT NULL,
                    type_maison       TEXT    DEFAULT 'maison',
                    zone_geographique TEXT    DEFAULT 'urbain',
                    statut            TEXT    DEFAULT 'disponible',
                    description       TEXT,
                    image_principale  TEXT,
                    images            TEXT,
                    latitude          REAL    DEFAULT 0,
                    longitude         REAL    DEFAULT 0,
                    id_proprietaire   INTEGER DEFAULT 1,
                    -- Équipements
                    wifi              INTEGER DEFAULT 0,
                    piscine           INTEGER DEFAULT 0,
                    parking           INTEGER DEFAULT 0,
                    climatisation     INTEGER DEFAULT 0,
                    tv                INTEGER DEFAULT 0,
                    cuisine           INTEGER DEFAULT 0,
                    balcon            INTEGER DEFAULT 0,
                    ascenseur         INTEGER DEFAULT 0,
                    -- Règles
                    non_fumeur        INTEGER DEFAULT 0,
                    animaux_interdits INTEGER DEFAULT 0,
                    pas_de_fete       INTEGER DEFAULT 0,
                    -- Métadonnées
                    date_creation     TEXT    DEFAULT (datetime('now')),
                    FOREIGN KEY (id_proprietaire) REFERENCES utilisateur(id)
                )
            """);

            // ── Table Location (Réservation) ───────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS location (
                    id                INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_maison         INTEGER NOT NULL,
                    id_utilisateur    INTEGER NOT NULL,
                    date_debut        TEXT    NOT NULL,
                    date_fin          TEXT    NOT NULL,
                    montant           REAL    NOT NULL,
                    montant_paye      REAL    DEFAULT 0,
                    penalite          REAL    DEFAULT 0,
                    reduction         REAL    DEFAULT 0,
                    code_promo        TEXT,
                    statut            TEXT    DEFAULT 'confirmée',
                    statut_paiement   TEXT    DEFAULT 'en_attente',
                    date_reservation  TEXT    DEFAULT (datetime('now')),
                    notes             TEXT,
                    FOREIGN KEY (id_maison)      REFERENCES maison(id),
                    FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id)
                )
            """);

            // ── Table Avis ─────────────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS avis (
                    id             INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_maison      INTEGER NOT NULL,
                    id_utilisateur INTEGER NOT NULL,
                    note           INTEGER NOT NULL CHECK(note BETWEEN 1 AND 5),
                    commentaire    TEXT,
                    date_avis      TEXT    DEFAULT (date('now')),
                    FOREIGN KEY (id_maison)      REFERENCES maison(id),
                    FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id),
                    UNIQUE(id_maison, id_utilisateur)  -- un avis par locataire par maison
                )
            """);

            // ── Table Notification ─────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS notification (
                    id             INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_utilisateur INTEGER NOT NULL,
                    titre          TEXT    NOT NULL,
                    message        TEXT,
                    type           TEXT    DEFAULT 'INFO',
                    lue            INTEGER DEFAULT 0,
                    date_creation  TEXT    DEFAULT (datetime('now')),
                    FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id)
                )
            """);

            // ── Table Paiement ─────────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS paiement (
                    id             INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_location    INTEGER NOT NULL,
                    montant        REAL    NOT NULL,
                    mode           TEXT    DEFAULT 'espèces',
                    statut         TEXT    DEFAULT 'payé',
                    reference      TEXT,
                    numero_transaction TEXT,
                    id_locataire    INTEGER,
                    id_proprietaire INTEGER,
                    id_maison       INTEGER,
                    montant_total   REAL DEFAULT 0,
                    commission_plateforme REAL DEFAULT 0,
                    montant_proprietaire REAL DEFAULT 0,
                    taux_commission REAL DEFAULT 0,
                    code_promo      TEXT,
                    reduction       REAL DEFAULT 0,
                    date_debut      TEXT,
                    date_fin        TEXT,
                    nom_locataire   TEXT,
                    nom_maison      TEXT,
                    date_paiement  TEXT    DEFAULT (datetime('now')),
                    FOREIGN KEY (id_location) REFERENCES location(id)
                )
            """);

            // ── Migrations colonnes existantes ─────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS app_parametre (
                    cle               TEXT PRIMARY KEY,
                    valeur            TEXT NOT NULL,
                    description       TEXT,
                    date_modification TEXT DEFAULT (datetime('now'))
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS tarif_saisonnier (
                    id                INTEGER PRIMARY KEY AUTOINCREMENT,
                    saison            TEXT UNIQUE NOT NULL,
                    zone_cible        TEXT DEFAULT 'toutes',
                    pourcentage       REAL DEFAULT 0,
                    actif             INTEGER DEFAULT 1,
                    date_modification TEXT DEFAULT (datetime('now'))
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS commission (
                    id                    INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_paiement           INTEGER NOT NULL,
                    id_proprietaire       INTEGER NOT NULL,
                    montant_paiement      REAL NOT NULL,
                    taux_commission       REAL NOT NULL,
                    montant_commission    REAL NOT NULL,
                    montant_proprietaire  REAL NOT NULL,
                    date_commission       TEXT DEFAULT (datetime('now')),
                    FOREIGN KEY (id_paiement) REFERENCES paiement(id),
                    FOREIGN KEY (id_proprietaire) REFERENCES utilisateur(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS promotion (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    code          TEXT UNIQUE NOT NULL,
                    description   TEXT,
                    type          TEXT DEFAULT 'code',
                    pourcentage   REAL NOT NULL CHECK(pourcentage >= 0 AND pourcentage <= 100),
                    date_debut    TEXT,
                    date_fin      TEXT,
                    actif         INTEGER DEFAULT 1,
                    date_creation TEXT DEFAULT (datetime('now'))
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS favori (
                    id             INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_utilisateur INTEGER NOT NULL,
                    id_maison      INTEGER NOT NULL,
                    date_creation  TEXT DEFAULT (datetime('now')),
                    FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id),
                    FOREIGN KEY (id_maison) REFERENCES maison(id),
                    UNIQUE(id_utilisateur, id_maison)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS historique_connexion (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_utilisateur  INTEGER,
                    email           TEXT,
                    succes          INTEGER DEFAULT 0,
                    message         TEXT,
                    date_connexion  TEXT DEFAULT (datetime('now')),
                    FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id)
                )
            """);

            runMigrations(stmt);

            // ── Données par défaut ─────────────────────────────────────────
            insertDefaultUsers(conn, stmt);
            migratePlainTextPasswords(conn);
            insertDefaultPlatformSettings(stmt);
            insertDefaultSeasonalPricing(stmt);
            insertDefaultPromotions(stmt);
            insertDemoMaisons(conn, stmt);
            assignDefaultHouseZones(stmt);
            insertDemoAvis(conn, stmt);

            System.out.println("[DB] ✅ Base de données Pro initialisée avec succès.");

        } catch (SQLException e) {
            System.err.println("[DB] ❌ Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Migrations pour ajouter les colonnes manquantes si la DB existante est ancienne. */
    private void runMigrations(Statement stmt) {
        String[][] migrations = {
            {"maison", "ville",              "ALTER TABLE maison ADD COLUMN ville TEXT DEFAULT ''"},
            {"maison", "salles_de_bain",     "ALTER TABLE maison ADD COLUMN salles_de_bain INTEGER DEFAULT 1"},
            {"maison", "latitude",           "ALTER TABLE maison ADD COLUMN latitude REAL DEFAULT 0"},
            {"maison", "longitude",          "ALTER TABLE maison ADD COLUMN longitude REAL DEFAULT 0"},
            {"maison", "wifi",               "ALTER TABLE maison ADD COLUMN wifi INTEGER DEFAULT 0"},
            {"maison", "piscine",            "ALTER TABLE maison ADD COLUMN piscine INTEGER DEFAULT 0"},
            {"maison", "parking",            "ALTER TABLE maison ADD COLUMN parking INTEGER DEFAULT 0"},
            {"maison", "climatisation",      "ALTER TABLE maison ADD COLUMN climatisation INTEGER DEFAULT 0"},
            {"maison", "tv",                 "ALTER TABLE maison ADD COLUMN tv INTEGER DEFAULT 0"},
            {"maison", "cuisine",            "ALTER TABLE maison ADD COLUMN cuisine INTEGER DEFAULT 0"},
            {"maison", "balcon",             "ALTER TABLE maison ADD COLUMN balcon INTEGER DEFAULT 0"},
            {"maison", "ascenseur",          "ALTER TABLE maison ADD COLUMN ascenseur INTEGER DEFAULT 0"},
            {"maison", "non_fumeur",         "ALTER TABLE maison ADD COLUMN non_fumeur INTEGER DEFAULT 0"},
            {"maison", "animaux_interdits",  "ALTER TABLE maison ADD COLUMN animaux_interdits INTEGER DEFAULT 0"},
            {"maison", "pas_de_fete",        "ALTER TABLE maison ADD COLUMN pas_de_fete INTEGER DEFAULT 0"},
            {"maison", "id_proprietaire",    "ALTER TABLE maison ADD COLUMN id_proprietaire INTEGER DEFAULT 1"},
            {"maison", "type_maison",        "ALTER TABLE maison ADD COLUMN type_maison TEXT DEFAULT 'maison'"},
            {"maison", "zone_geographique",  "ALTER TABLE maison ADD COLUMN zone_geographique TEXT DEFAULT 'urbain'"},
            {"location","montant_paye",      "ALTER TABLE location ADD COLUMN montant_paye REAL DEFAULT 0"},
            {"location","penalite",          "ALTER TABLE location ADD COLUMN penalite REAL DEFAULT 0"},
            {"location","reduction",         "ALTER TABLE location ADD COLUMN reduction REAL DEFAULT 0"},
            {"location","code_promo",        "ALTER TABLE location ADD COLUMN code_promo TEXT"},
            {"location","statut",            "ALTER TABLE location ADD COLUMN statut TEXT DEFAULT 'confirmée'"},
            {"location","statut_paiement",   "ALTER TABLE location ADD COLUMN statut_paiement TEXT DEFAULT 'en_attente'"},
            {"location","date_reservation",  "ALTER TABLE location ADD COLUMN date_reservation TEXT"},
            {"utilisateur","telephone",      "ALTER TABLE utilisateur ADD COLUMN telephone TEXT"},
            {"utilisateur","avatar",         "ALTER TABLE utilisateur ADD COLUMN avatar TEXT"},
            {"utilisateur","statut_compte",  "ALTER TABLE utilisateur ADD COLUMN statut_compte TEXT DEFAULT 'Actif'"},
            {"utilisateur","actif",          "ALTER TABLE utilisateur ADD COLUMN actif INTEGER DEFAULT 1"},
            {"paiement","numero_transaction","ALTER TABLE paiement ADD COLUMN numero_transaction TEXT"},
            {"paiement","id_locataire",      "ALTER TABLE paiement ADD COLUMN id_locataire INTEGER"},
            {"paiement","id_proprietaire",   "ALTER TABLE paiement ADD COLUMN id_proprietaire INTEGER"},
            {"paiement","id_maison",         "ALTER TABLE paiement ADD COLUMN id_maison INTEGER"},
            {"paiement","montant_total",     "ALTER TABLE paiement ADD COLUMN montant_total REAL DEFAULT 0"},
            {"paiement","commission_plateforme","ALTER TABLE paiement ADD COLUMN commission_plateforme REAL DEFAULT 0"},
            {"paiement","montant_proprietaire","ALTER TABLE paiement ADD COLUMN montant_proprietaire REAL DEFAULT 0"},
            {"paiement","taux_commission",   "ALTER TABLE paiement ADD COLUMN taux_commission REAL DEFAULT 0"},
            {"paiement","code_promo",        "ALTER TABLE paiement ADD COLUMN code_promo TEXT"},
            {"paiement","reduction",         "ALTER TABLE paiement ADD COLUMN reduction REAL DEFAULT 0"},
            {"paiement","date_debut",        "ALTER TABLE paiement ADD COLUMN date_debut TEXT"},
            {"paiement","date_fin",          "ALTER TABLE paiement ADD COLUMN date_fin TEXT"},
            {"paiement","nom_locataire",     "ALTER TABLE paiement ADD COLUMN nom_locataire TEXT"},
            {"paiement","nom_maison",        "ALTER TABLE paiement ADD COLUMN nom_maison TEXT"},
        };
        for (String[] m : migrations) {
            try { stmt.execute(m[2]); }
            catch (SQLException ignored) {} // colonne existe déjà
        }
        try { stmt.execute("UPDATE utilisateur SET statut_compte='Actif' WHERE statut_compte IS NULL OR statut_compte=''"); }
        catch (SQLException ignored) {}
        try { stmt.execute("UPDATE utilisateur SET statut_compte='Désactivé' WHERE actif=0 AND statut_compte='Actif'"); }
        catch (SQLException ignored) {}
    }

    private void insertDefaultUsers(Connection conn, Statement stmt) throws SQLException {
        // Admin
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM utilisateur WHERE role='admin'");
        if (rs.next() && rs.getInt(1) == 0) {
            stmt.execute("""
                INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, role, telephone)
                VALUES ('Admin', 'Super', 'admin@houserental.com', 'admin123', 'admin', '+212600000000')
            """);
        }
        // Propriétaire de démo
        rs = stmt.executeQuery("SELECT COUNT(*) FROM utilisateur WHERE role='proprietaire'");
        if (rs.next() && rs.getInt(1) == 0) {
            stmt.execute("""
                INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, role, telephone)
                VALUES ('Alaoui', 'Mohammed', 'proprio@houserental.com', 'proprio123', 'proprietaire', '+212661234567')
            """);
        }
        // Locataire de démo
        rs = stmt.executeQuery("SELECT COUNT(*) FROM utilisateur WHERE role='locataire'");
        if (rs.next() && rs.getInt(1) == 0) {
            stmt.execute("""
                INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, role, telephone)
                VALUES ('Benali', 'Fatima', 'fatima@email.com', 'user123', 'locataire', '+212677654321')
            """);
        }
    }

    private void migratePlainTextPasswords(Connection conn) throws SQLException {
        String selectSql = "SELECT id, mot_de_passe FROM utilisateur WHERE mot_de_passe NOT LIKE 'PBKDF2$%'";
        String updateSql = "UPDATE utilisateur SET mot_de_passe=? WHERE id=?";
        try (PreparedStatement select = conn.prepareStatement(selectSql);
             ResultSet rs = select.executeQuery();
             PreparedStatement update = conn.prepareStatement(updateSql)) {
            while (rs.next()) {
                update.setString(1, SecurityUtil.hashPassword(rs.getString("mot_de_passe")));
                update.setInt(2, rs.getInt("id"));
                update.addBatch();
            }
            update.executeBatch();
        }
    }

    private void insertDefaultPlatformSettings(Statement stmt) throws SQLException {
        stmt.execute("""
            INSERT OR IGNORE INTO app_parametre (cle, valeur, description)
            VALUES ('commission_plateforme', '12', 'Commission admin en pourcentage')
        """);
        stmt.execute("""
            INSERT OR IGNORE INTO app_parametre (cle, valeur, description)
            VALUES ('reduction_client_fidele', '8', 'Reduction pour les clients ayant au moins trois paiements')
        """);
    }

    private void insertDefaultSeasonalPricing(Statement stmt) throws SQLException {
        stmt.execute("""
            INSERT OR IGNORE INTO tarif_saisonnier (saison, zone_cible, pourcentage, actif)
            VALUES ('ete', 'mer', 25, 1)
        """);
        stmt.execute("""
            INSERT OR IGNORE INTO tarif_saisonnier (saison, zone_cible, pourcentage, actif)
            VALUES ('hiver', 'montagne', 20, 1)
        """);
        stmt.execute("""
            INSERT OR IGNORE INTO tarif_saisonnier (saison, zone_cible, pourcentage, actif)
            VALUES ('basse_saison', 'toutes', -10, 1)
        """);
    }

    private void insertDefaultPromotions(Statement stmt) throws SQLException {
        stmt.execute("""
            INSERT OR IGNORE INTO promotion (code, description, type, pourcentage, actif)
            VALUES ('WELCOME10', 'Reduction de bienvenue', 'code', 10, 1)
        """);
        stmt.execute("""
            INSERT OR IGNORE INTO promotion (code, description, type, pourcentage, actif)
            VALUES ('SUMMER15', 'Promotion ete', 'saison', 15, 1)
        """);
    }

    private void assignDefaultHouseZones(Statement stmt) throws SQLException {
        stmt.execute("UPDATE maison SET zone_geographique='mer' WHERE LOWER(ville) IN ('agadir','tanger','rabat') AND (zone_geographique IS NULL OR zone_geographique='' OR zone_geographique='urbain')");
        stmt.execute("UPDATE maison SET zone_geographique='montagne' WHERE LOWER(ville) IN ('marrakech','fes','fÃ¨s','meknes','meknÃ¨s') AND (zone_geographique IS NULL OR zone_geographique='' OR zone_geographique='urbain')");
        stmt.execute("UPDATE maison SET type_maison='villa' WHERE LOWER(adresse) LIKE '%villa%' OR LOWER(description) LIKE '%villa%'");
        stmt.execute("UPDATE maison SET type_maison='appartement' WHERE LOWER(description) LIKE '%appartement%' OR LOWER(description) LIKE '%studio%'");
    }

    private void insertDemoMaisons(Connection conn, Statement stmt) throws SQLException {
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM maison");
        if (rs.next() && rs.getInt(1) > 0) return;

        String sql = """
            INSERT INTO maison (adresse, ville, surface, chambres, salles_de_bain, prix, statut,
                                description, latitude, longitude,
                                wifi, piscine, parking, climatisation, tv, cuisine, balcon,
                                non_fumeur, animaux_interdits, id_proprietaire)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,2)
        """;
        Object[][] data = {
            {"12 Rue des Roses", "Casablanca", 120.0, 3, 2, 5500.0, "disponible",
             "Belle villa moderne avec jardin. Cuisine équipée, salon spacieux, terrasse panoramique. Idéale pour famille.",
             33.5731, -7.5898, 1,1,1,1,1,1,1, 1,0},
            {"45 Avenue Hassan II", "Rabat", 85.0, 2, 1, 3800.0, "disponible",
             "Appartement lumineux au cœur de Rabat. Vue sur mer depuis le balcon. Proche commerces.",
             34.0209, -6.8416, 1,0,0,1,1,1,1, 1,1},
            {"8 Boulevard Anfa", "Casablanca", 200.0, 5, 3, 12000.0, "disponible",
             "Villa de luxe avec piscine privée, 5 chambres, salle de sport, garage double. Quartier résidentiel calme.",
             33.5894, -7.6418, 1,1,1,1,1,1,1, 1,1},
            {"23 Rue Ibn Battouta", "Marrakech", 65.0, 1, 1, 2200.0, "disponible",
             "Studio rénové dans la médina. Déco authentique, tout confort. Proche des souks.",
             31.6295, -7.9811, 1,0,0,0,1,1,0, 1,1},
            {"Route de Fès", "Meknès", 150.0, 4, 2, 7000.0, "disponible",
             "Maison traditionnelle avec riad intérieur. 4 chambres, 3 SDB, hammam privatif.",
             33.8935, -5.5473, 0,1,1,1,1,1,1, 1,0},
            {"15 Corniche", "Agadir", 110.0, 3, 2, 6000.0, "disponible",
             "Villa bord de mer avec accès direct à la plage. Terrasse vue océan. Parking privé.",
             30.4278, -9.5981, 1,1,1,1,1,1,1, 1,0},
            {"Rue Zerktouni", "Tanger", 90.0, 2, 1, 4200.0, "disponible",
             "Appartement moderne face au détroit de Gibraltar. Vue imprenable, quartier calme.",
             35.7595, -5.8340, 1,0,1,1,1,1,1, 1,1},
            {"Avenue Med V", "Fès", 130.0, 3, 2, 4800.0, "maintenance",
             "Villa avec jardin arboré, piscine, 3 chambres climatisées. À 5 min du centre-ville.",
             34.0181, -5.0078, 1,1,1,1,1,1,0, 1,0},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] row : data) {
                ps.setString(1, (String) row[0]);
                ps.setString(2, (String) row[1]);
                ps.setDouble(3, (double) row[2]);
                ps.setInt(4, (int) row[3]);
                ps.setInt(5, (int) row[4]);
                ps.setDouble(6, (double) row[5]);
                ps.setString(7, (String) row[6]);
                ps.setString(8, (String) row[7]);
                ps.setDouble(9, (double) row[8]);
                ps.setDouble(10, (double) row[9]);
                for (int i = 10; i < row.length; i++) {
                    ps.setInt(i + 1, (int) row[i]);
                }
                ps.executeUpdate();
            }
        }
        System.out.println("[DB] ✅ Maisons de démo insérées.");
    }

    private void insertDemoAvis(Connection conn, Statement stmt) throws SQLException {
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM avis");
        if (rs.next() && rs.getInt(1) > 0) return;

        String sql = "INSERT OR IGNORE INTO avis (id_maison, id_utilisateur, note, commentaire, date_avis) VALUES (?,?,?,?,?)";
        Object[][] avis = {
            {1, 3, 5, "Magnifique villa, propre et bien équipée. Je recommande vivement !", "2025-01-10"},
            {2, 3, 4, "Bel appartement, emplacement idéal. Quelques détails à améliorer.", "2025-02-05"},
            {3, 3, 5, "Villa exceptionnelle, piscine parfaite. Service top.", "2025-03-12"},
            {5, 3, 4, "Maison traditionnelle authentique, très agréable.", "2025-04-01"},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] a : avis) {
                ps.setInt(1, (int) a[0]);
                ps.setInt(2, (int) a[1]);
                ps.setInt(3, (int) a[2]);
                ps.setString(4, (String) a[3]);
                ps.setString(5, (String) a[4]);
                ps.executeUpdate();
            }
        }
        System.out.println("[DB] ✅ Avis de démo insérés.");
    }
}
