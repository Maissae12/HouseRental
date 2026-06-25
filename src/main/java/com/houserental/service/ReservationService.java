package com.houserental.service;

import com.houserental.dao.*;
import com.houserental.model.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * ReservationService — couche métier principale.
 *
 * Responsabilités :
 *  - Réservation avec vérification de disponibilité anti-double-booking
 *  - Modification de réservation
 *  - Annulation avec calcul de pénalités
 *  - Paiement (total / partiel / acompte)
 *  - Notifications automatiques
 */
public class ReservationService {

    private static ReservationService instance;
    private final MaisonDAO    maisonDAO    = MaisonDAO.getInstance();
    private final LocationDAO  locationDAO  = LocationDAO.getInstance();
    private final NotificationDAO notifDAO  = NotificationDAO.getInstance();
    private final TarificationService tarificationService = TarificationService.getInstance();

    public static ReservationService getInstance() {
        if (instance == null) instance = new ReservationService();
        return instance;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Réservation
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Crée une nouvelle réservation de façon atomique.
     * Vérifie la disponibilité réelle (pas seulement le statut) pour éviter
     * les doubles réservations si la maison est en mode "location multiple".
     */
    public Result reserver(int idMaison, int idUtilisateur,
                           LocalDate dateDebut, LocalDate dateFin) {
        // Validations
        if (dateDebut == null || dateFin == null)
            return Result.error("Dates invalides.");
        if (!dateFin.isAfter(dateDebut))
            return Result.error("La date de fin doit être après la date de début.");
        if (dateDebut.isBefore(LocalDate.now()))
            return Result.error("La date de début ne peut pas être dans le passé.");

        Maison m = maisonDAO.findById(idMaison);
        if (m == null)
            return Result.error("Maison introuvable.");
        if ("hors_service".equalsIgnoreCase(m.getStatut()))
            return Result.error("Cette maison est hors service.");
        if ("maintenance".equalsIgnoreCase(m.getStatut()))
            return Result.error("Cette maison est en maintenance.");

        // Vérification anti double-booking (check réel des dates)
        if (!locationDAO.isDisponible(idMaison, dateDebut, dateFin, null))
            return Result.error("Ces dates sont déjà réservées. Veuillez choisir d'autres dates.");

        // Calcul montant
        long jours = ChronoUnit.DAYS.between(dateDebut, dateFin);
        double montant = tarificationService.calculerMontantSaisonnier(m, dateDebut, dateFin);

        // Création de la location
        Location loc = new Location(0, idMaison, idUtilisateur, dateDebut, dateFin, montant);
        loc.setStatut("en_attente");
        loc.setStatutPaiement("en_attente");

        int idLocation = locationDAO.insertAndReturnId(loc);
        if (idLocation <= 0)
            return Result.error("Erreur lors de l'enregistrement de la réservation.");
        loc.setId(idLocation);

        // Notification locataire : paiement requis, sans validation manuelle admin.
        notifDAO.insert(new Notification(idUtilisateur, "Réservation en attente de paiement",
            String.format("Votre réservation pour \"%s\" du %s au %s est créée. Elle sera confirmée automatiquement après paiement. Montant : %,.0f MAD.",
                m.getAdresse(), dateDebut, dateFin, montant),
            Notification.Type.INFO));

        return Result.success(
            String.format("Réservation créée. Payez maintenant pour la confirmer automatiquement. Montant total : %,.0f MAD pour %d jours.", montant, jours),
            montant,
            idLocation
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Modification
    // ─────────────────────────────────────────────────────────────────────────

    public Result modifierReservation(Location loc, LocalDate nouvelleDebut, LocalDate nouvelleFin) {
        if (nouvelleDebut == null || nouvelleFin == null)
            return Result.error("Dates invalides.");
        if (!nouvelleFin.isAfter(nouvelleDebut))
            return Result.error("La date de fin doit être après la date de début.");
        if (!"confirmée".equalsIgnoreCase(loc.getStatut()) && !"en_attente".equalsIgnoreCase(loc.getStatut()))
            return Result.error("Seules les réservations confirmées peuvent être modifiées.");

        // Vérification disponibilité (en excluant la réservation actuelle)
        if (!locationDAO.isDisponible(loc.getIdMaison(), nouvelleDebut, nouvelleFin, loc.getId()))
            return Result.error("Ces nouvelles dates ne sont pas disponibles.");

        Maison m = maisonDAO.findById(loc.getIdMaison());
        if (m == null) return Result.error("Maison introuvable.");

        long jours = ChronoUnit.DAYS.between(nouvelleDebut, nouvelleFin);
        double nouveauMontant = (m.getPrix() / 30.0) * jours;

        if (!locationDAO.updateDates(loc.getId(), nouvelleDebut, nouvelleFin, nouveauMontant))
            return Result.error("Erreur lors de la modification.");

        // Notification
        notifDAO.insert(new Notification(loc.getIdUtilisateur(), "Réservation modifiée",
            String.format("Votre réservation pour « %s » a été modifiée : du %s au %s.",
                m.getAdresse(), nouvelleDebut, nouvelleFin),
            Notification.Type.INFO));

        return Result.success(
            String.format("Réservation modifiée ! Nouveau montant : %,.0f MAD pour %d jours.", nouveauMontant, jours),
            nouveauMontant
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Annulation
    // ─────────────────────────────────────────────────────────────────────────

    public Result annuler(Location loc) {
        if (!loc.isAnnulable())
            return Result.error("Cette réservation ne peut plus être annulée.");

        double penalite = loc.calculerPenaliteAnnulation();

        if (!locationDAO.annuler(loc.getId(), penalite))
            return Result.error("Erreur lors de l'annulation.");

        // Remettre la maison disponible si c'est la seule réservation active
        long autresActives = locationDAO.findByMaison(loc.getIdMaison()).stream()
            .filter(l -> l.getId() != loc.getId() && "confirmée".equalsIgnoreCase(l.getStatut()))
            .count();
        if (autresActives == 0)
            maisonDAO.updateStatut(loc.getIdMaison(), "disponible");

        String msg;
        if (penalite > 0) {
            msg = String.format("Réservation annulée. Pénalité appliquée : %,.0f MAD (%.0f%% du montant).",
                penalite, (penalite / loc.getMontant()) * 100);
        } else {
            msg = "Réservation annulée sans pénalité.";
        }

        // Notification
        notifDAO.insert(new Notification(loc.getIdUtilisateur(), "Réservation annulée ❌",
            msg, Notification.Type.RESERVATION_ANNULEE));

        return Result.success(msg, penalite);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Paiement
    // ─────────────────────────────────────────────────────────────────────────

    public Result payerAcompte(Location loc, double montantPaye) {
        if (montantPaye <= 0)
            return Result.error("Le montant doit être positif.");
        if (montantPaye > loc.getMontantRestant())
            return Result.error(String.format(
                "Le montant saisi (%.0f MAD) dépasse le restant dû (%.0f MAD).",
                montantPaye, loc.getMontantRestant()));

        if (!locationDAO.enregistrerPaiement(loc.getId(), montantPaye))
            return Result.error("Erreur lors de l'enregistrement du paiement.");

        double restant = loc.getMontantRestant() - montantPaye;
        String msg = restant <= 0
            ? String.format("Paiement total de %,.0f MAD enregistré. 🎉 Merci !", montantPaye)
            : String.format("Paiement de %,.0f MAD enregistré. Restant dû : %,.0f MAD.", montantPaye, restant);

        notifDAO.insert(new Notification(loc.getIdUtilisateur(), "Paiement reçu 💳",
            msg, Notification.Type.PAIEMENT_RECU));

        return Result.success(msg, montantPaye);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Calcul prix
    // ─────────────────────────────────────────────────────────────────────────

    public double calculerMontant(double prixMensuel, LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null || !fin.isAfter(debut)) return 0;
        long jours = ChronoUnit.DAYS.between(debut, fin);
        return (prixMensuel / 30.0) * jours;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Résultat
    // ─────────────────────────────────────────────────────────────────────────

    public static class Result {
        private final boolean success;
        private final String  message;
        private final double  montant;
        private final int idLocation;

        private Result(boolean success, String message, double montant) {
            this(success, message, montant, 0);
        }

        private Result(boolean success, String message, double montant, int idLocation) {
            this.success = success;
            this.message = message;
            this.montant = montant;
            this.idLocation = idLocation;
        }

        public static Result success(String msg, double montant) { return new Result(true, msg, montant); }
        public static Result success(String msg, double montant, int idLocation) { return new Result(true, msg, montant, idLocation); }
        public static Result error(String msg)                   { return new Result(false, msg, 0); }

        public boolean isSuccess() { return success; }
        public String  getMessage(){ return message; }
        public double  getMontant(){ return montant; }
        public int getIdLocation(){ return idLocation; }
    }
}
