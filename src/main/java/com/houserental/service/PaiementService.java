package com.houserental.service;

import com.houserental.dao.*;
import com.houserental.model.*;

public class PaiementService {
    private static PaiementService instance;
    private final PaiementDAO paiementDAO = PaiementDAO.getInstance();
    private final MaisonDAO maisonDAO = MaisonDAO.getInstance();
    private final UtilisateurDAO utilisateurDAO = UtilisateurDAO.getInstance();
    private final ParametreDAO parametreDAO = ParametreDAO.getInstance();
    private final NotificationDAO notifDAO = NotificationDAO.getInstance();

    public static PaiementService getInstance() {
        if (instance == null) instance = new PaiementService();
        return instance;
    }

    public Result payer(Location loc, double montant, String mode) {
        if (loc == null) return Result.error("Reservation introuvable.");
        if (montant <= 0) return Result.error("Le montant doit etre positif.");
        if (montant > loc.getMontantRestant() + 0.01)
            return Result.error("Le montant depasse le restant du.");

        Maison maison = maisonDAO.findById(loc.getIdMaison());
        Utilisateur locataire = utilisateurDAO.findById(loc.getIdUtilisateur());
        if (maison == null || locataire == null) return Result.error("Donnees de paiement incompletes.");

        double commission = parametreDAO.getDouble("commission_plateforme", 12);
        Paiement paiement = paiementDAO.enregistrerPaiement(loc, maison, locataire, montant, mode, commission);
        if (paiement == null) return Result.error("Erreur lors de l'enregistrement du paiement.");

        if (montant + loc.getMontantPaye() >= loc.getMontant() - 0.01) {
            maisonDAO.updateStatut(maison.getId(), "occupée");
        }

        notifDAO.insert(new Notification(loc.getIdUtilisateur(), "Paiement effectué",
            String.format("Transaction %s : %,.0f MAD payés pour %s. Réservation confirmée automatiquement.",
                paiement.getNumeroTransaction(), paiement.getMontant(), maison.getAdresse()),
            Notification.Type.PAIEMENT_RECU));

        if (maison.getIdProprietaire() > 0) {
            notifDAO.insert(new Notification(maison.getIdProprietaire(), "Nouvelle réservation payée",
                String.format("Locataire : %s\nMaison : %s\nDébut : %s\nFin : %s\nMontant payé : %,.0f MAD\nNet propriétaire : %,.0f MAD.",
                    locataire.getNomComplet(), maison.getAdresse(), loc.getDateDebut(), loc.getDateFin(),
                    paiement.getMontant(), paiement.getMontantProprietaire()),
                Notification.Type.PAIEMENT_RECU));
        }
        return Result.success("Paiement enregistré et réservation confirmée automatiquement.", paiement);
    }

    public record Result(boolean success, String message, Paiement paiement) {
        public static Result success(String message, Paiement paiement) {
            return new Result(true, message, paiement);
        }

        public static Result error(String message) {
            return new Result(false, message, null);
        }
    }
}
