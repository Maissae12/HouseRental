-- HouseRental Pro - extensions avancees
-- A executer uniquement si vous gerez la base manuellement.
-- L'application applique deja ces migrations au demarrage via DatabaseManager.

ALTER TABLE maison ADD COLUMN type_maison TEXT DEFAULT 'maison';
ALTER TABLE maison ADD COLUMN zone_geographique TEXT DEFAULT 'urbain';
ALTER TABLE location ADD COLUMN reduction REAL DEFAULT 0;
ALTER TABLE location ADD COLUMN code_promo TEXT;

ALTER TABLE paiement ADD COLUMN numero_transaction TEXT;
ALTER TABLE paiement ADD COLUMN id_locataire INTEGER;
ALTER TABLE paiement ADD COLUMN id_proprietaire INTEGER;
ALTER TABLE paiement ADD COLUMN id_maison INTEGER;
ALTER TABLE paiement ADD COLUMN montant_total REAL DEFAULT 0;
ALTER TABLE paiement ADD COLUMN commission_plateforme REAL DEFAULT 0;
ALTER TABLE paiement ADD COLUMN montant_proprietaire REAL DEFAULT 0;
ALTER TABLE paiement ADD COLUMN taux_commission REAL DEFAULT 0;
ALTER TABLE paiement ADD COLUMN code_promo TEXT;
ALTER TABLE paiement ADD COLUMN reduction REAL DEFAULT 0;
ALTER TABLE paiement ADD COLUMN date_debut TEXT;
ALTER TABLE paiement ADD COLUMN date_fin TEXT;
ALTER TABLE paiement ADD COLUMN nom_locataire TEXT;
ALTER TABLE paiement ADD COLUMN nom_maison TEXT;

CREATE TABLE IF NOT EXISTS app_parametre (
    cle TEXT PRIMARY KEY,
    valeur TEXT NOT NULL,
    description TEXT,
    date_modification TEXT DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS tarif_saisonnier (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    saison TEXT UNIQUE NOT NULL,
    zone_cible TEXT DEFAULT 'toutes',
    pourcentage REAL DEFAULT 0,
    actif INTEGER DEFAULT 1,
    date_modification TEXT DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS commission (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_paiement INTEGER NOT NULL,
    id_proprietaire INTEGER NOT NULL,
    montant_paiement REAL NOT NULL,
    taux_commission REAL NOT NULL,
    montant_commission REAL NOT NULL,
    montant_proprietaire REAL NOT NULL,
    date_commission TEXT DEFAULT (datetime('now')),
    FOREIGN KEY (id_paiement) REFERENCES paiement(id),
    FOREIGN KEY (id_proprietaire) REFERENCES utilisateur(id)
);

CREATE TABLE IF NOT EXISTS promotion (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    code TEXT UNIQUE NOT NULL,
    description TEXT,
    type TEXT DEFAULT 'code',
    pourcentage REAL NOT NULL CHECK(pourcentage >= 0 AND pourcentage <= 100),
    date_debut TEXT,
    date_fin TEXT,
    actif INTEGER DEFAULT 1,
    date_creation TEXT DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS favori (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_utilisateur INTEGER NOT NULL,
    id_maison INTEGER NOT NULL,
    date_creation TEXT DEFAULT (datetime('now')),
    FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id),
    FOREIGN KEY (id_maison) REFERENCES maison(id),
    UNIQUE(id_utilisateur, id_maison)
);

INSERT OR IGNORE INTO app_parametre (cle, valeur, description)
VALUES ('commission_plateforme', '12', 'Commission admin en pourcentage');

INSERT OR IGNORE INTO app_parametre (cle, valeur, description)
VALUES ('reduction_client_fidele', '8', 'Reduction pour clients fideles');

INSERT OR IGNORE INTO tarif_saisonnier (saison, zone_cible, pourcentage, actif)
VALUES ('ete', 'mer', 25, 1), ('hiver', 'montagne', 20, 1), ('basse_saison', 'toutes', -10, 1);

INSERT OR IGNORE INTO promotion (code, description, type, pourcentage, actif)
VALUES ('WELCOME10', 'Reduction de bienvenue', 'code', 10, 1),
       ('SUMMER15', 'Promotion ete', 'saison', 15, 1);
