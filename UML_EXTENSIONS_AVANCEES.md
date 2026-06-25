# UML - extensions avancees

```mermaid
classDiagram
    class Maison {
        int id
        String adresse
        double prix
        String typeMaison
        String zoneGeographique
    }
    class Location {
        int id
        double montant
        double montantPaye
        double reduction
        String codePromo
    }
    class Paiement {
        int id
        String numeroTransaction
        double montant
        double commissionPlateforme
        double montantProprietaire
    }
    class TarifSaisonnier {
        String saison
        String zoneCible
        double pourcentage
    }
    class Promotion {
        String code
        double pourcentage
        boolean actif
    }
    class Favori {
        int idUtilisateur
        int idMaison
    }
    class Utilisateur {
        int id
        String role
        String motDePasseHash
    }

    Utilisateur "1" --> "*" Location
    Maison "1" --> "*" Location
    Location "1" --> "*" Paiement
    Utilisateur "1" --> "*" Favori
    Maison "1" --> "*" Favori
    TarifSaisonnier ..> Maison : applique selon zone
    Promotion ..> Location : reduction
```

```mermaid
sequenceDiagram
    participant L as Locataire
    participant UI as JavaFX
    participant R as ReservationService
    participant T as TarificationService
    participant P as PaiementService
    participant DB as SQLite

    L->>UI: Choisit maison et dates
    UI->>T: calculerMontantSaisonnier()
    UI->>R: reserver()
    R->>DB: INSERT location
    UI->>P: payer()
    P->>DB: INSERT paiement + commission
    P-->>UI: carte transaction
```
