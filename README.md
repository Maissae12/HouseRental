# 🏠 HouseRental Pro v2.0

Application professionnelle de gestion et location de maisons — Java + JavaFX + SQLite.

## 🚀 Lancement rapide

```bash
# Compiler
mvn clean compile

# Lancer
mvn javafx:run

# Générer un JAR exécutable
mvn package
java -jar target/HouseRentalPro-2.0-all.jar
```

## 🔑 Comptes de démo

| Rôle          | Email                          | Mot de passe |
|---------------|-------------------------------|--------------|
| Admin         | admin@houserental.com         | admin123     |
| Propriétaire  | proprio@houserental.com       | proprio123   |
| Locataire     | fatima@email.com              | user123      |

## 📁 Structure du projet

```
src/main/java/com/houserental/
├── MainApp.java                    ← Point d'entrée
├── model/                          ← Entités métier
│   ├── Maison.java                 ← + équipements, règles, GPS
│   ├── Location.java               ← + pénalités, paiement partiel
│   ├── Utilisateur.java            ← Multi-rôles
│   ├── Avis.java                   ← Notes 1-5 étoiles
│   └── Notification.java          ← Notifications internes
├── dao/                            ← Accès données SQLite
│   ├── MaisonDAO.java              ← CRUD + filtres avancés + tri
│   ├── LocationDAO.java            ← + disponibilité + paiement
│   ├── AvisDAO.java
│   ├── UtilisateurDAO.java
│   └── NotificationDAO.java
├── service/                        ← Logique métier
│   ├── ReservationService.java     ← Réserver/annuler/modifier/payer
│   ├── PdfService.java             ← Contrats + Factures + Reçus
│   └── ExcelService.java          ← Export maisons/réservations/users
├── controller/                     ← JavaFX MVC
│   ├── LoginController.java
│   ├── AdminDashboardController.java
│   ├── UserDashboardController.java
│   ├── MaisonDetailController.java
│   ├── MaisonFormController.java
│   └── ModifierReservationController.java
└── util/
    ├── DatabaseManager.java        ← Init DB + migrations
    ├── SessionManager.java
    ├── AlertUtil.java
    └── ImageUtil.java

src/main/resources/com/houserental/
├── fxml/           ← Interfaces (Login, Admin, User, Detail, Form)
└── css/
    ├── styles.css  ← Thème clair premium
    └── dark.css    ← Override mode sombre
```

## ✅ Fonctionnalités implémentées

### 📅 Réservations avancées
- ✅ Vérification disponibilité réelle (anti-double-booking SQL)
- ✅ Annulation avec calcul pénalités (< 24h = 100%, 1-3j = 50%, 3-7j = 20%)
- ✅ Modification de dates avec nouveau calcul montant
- ✅ Paiement total / partiel / acompte
- ✅ Calcul automatique du prix selon les dates
- ✅ Historique des paiements (table `paiement`)

### 🔍 Recherche intelligente
- ✅ Recherche live par adresse/ville
- ✅ Filtres : ville, prix min/max, chambres min
- ✅ Filtres équipements : WiFi, Piscine, Parking, Climatisation
- ✅ Tri : plus récent, prix ↑, prix ↓, meilleures notes

### ⭐ Système d'avis
- ✅ Notes 1-5 étoiles avec commentaire et date
- ✅ Moyenne automatique calculée en SQL
- ✅ Affichage par maison avec nom du locataire
- ✅ Un seul avis par locataire par maison (contrainte DB)
- ✅ Modération admin (suppression)

### 📆 Calendrier des disponibilités
- ✅ Calendrier mensuel interactif JavaFX
- ✅ Dates réservées en rouge, disponibles en vert, aujourd'hui en bleu
- ✅ Navigation mois précédent / suivant
- ✅ Tooltips sur chaque cellule

### 🔔 Notifications internes
- ✅ Réservation confirmée, annulée
- ✅ Paiement reçu
- ✅ Badge compteur notifications non lues
- ✅ Marquer comme lu (unitaire + tout)

### 🏠 Gestion avancée des maisons
- ✅ Statuts : disponible, occupée, maintenance, hors_service
- ✅ Équipements : WiFi, Piscine, Parking, Clim, TV, Cuisine, Balcon, Ascenseur
- ✅ Règles : Non-fumeur, Animaux interdits, Pas de fête
- ✅ Coordonnées GPS (lat/lng)
- ✅ Galerie photos multiples

### 👥 Multi-utilisateurs
- ✅ Admin : tous les accès, stats, modération
- ✅ Propriétaire : ses maisons
- ✅ Locataire : réserver, payer, noter

### 🧾 Documents PDF
- ✅ Contrat de location (iText)
- ✅ Facture détaillée
- ✅ Reçu de paiement

### 📊 Export Excel
- ✅ Export maisons (Apache POI)
- ✅ Export réservations avec totaux
- ✅ Export utilisateurs

### 🎨 Interface
- ✅ Design premium Airbnb-inspired
- ✅ Dark mode toggle
- ✅ Cartes maisons avec hover animations
- ✅ Badges colorés statuts
- ✅ Graphiques revenus mensuels (BarChart)
- ✅ Diagramme circulaire statuts maisons (PieChart)
- ✅ KPI Dashboard

### 🗄️ Base de données
- ✅ SQLite avec WAL (performances)
- ✅ Clés étrangères activées
- ✅ Migrations automatiques
- ✅ 8 maisons de démo pré-chargées
- ✅ Avis de démo

## 📋 Prérequis

- Java 17+
- Maven 3.8+
- JavaFX 21 (géré par Maven)

## 🔧 Dépendances Maven principales

| Bibliothèque | Version | Usage |
|---|---|---|
| JavaFX | 21.0.2 | Interface graphique |
| SQLite JDBC | 3.45.1 | Base de données |
| iText | 5.5.13 | Génération PDF |
| Apache POI | 5.2.5 | Export Excel |
| JavaMail | 2.0.1 | Email (prêt à configurer) |
| Gson | 2.10.1 | JSON |

