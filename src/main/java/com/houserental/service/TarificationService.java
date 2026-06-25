package com.houserental.service;

import com.houserental.dao.TarifSaisonnierDAO;
import com.houserental.model.Maison;

import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;

public class TarificationService {
    private static TarificationService instance;
    private final TarifSaisonnierDAO tarifDAO = TarifSaisonnierDAO.getInstance();

    public static TarificationService getInstance() {
        if (instance == null) instance = new TarificationService();
        return instance;
    }

    public double calculerMontantNormal(Maison maison, LocalDate debut, LocalDate fin) {
        if (maison == null || debut == null || fin == null || !fin.isAfter(debut)) return 0;
        long jours = ChronoUnit.DAYS.between(debut, fin);
        return (maison.getPrix() / 30.0) * jours;
    }

    public double calculerMontantSaisonnier(Maison maison, LocalDate debut, LocalDate fin) {
        if (maison == null || debut == null || fin == null || !fin.isAfter(debut)) return 0;
        double total = 0;
        for (LocalDate d = debut; d.isBefore(fin); d = d.plusDays(1)) {
            double pct = getPourcentageApplicable(maison, d);
            total += (maison.getPrix() / 30.0) * (1.0 + pct / 100.0);
        }
        return roundMoney(total);
    }

    public double getPourcentageApplicable(Maison maison, LocalDate date) {
        String saison = getSaison(date);
        String zone = getZoneMaison(maison);
        return tarifDAO.getPourcentage(saison, zone);
    }

    public String getSaison(LocalDate date) {
        Month m = (date != null ? date : LocalDate.now()).getMonth();
        if (m == Month.JUNE || m == Month.JULY || m == Month.AUGUST) return "ete";
        if (m == Month.DECEMBER || m == Month.JANUARY || m == Month.FEBRUARY) return "hiver";
        return "basse_saison";
    }

    public String getZoneMaison(Maison maison) {
        if (maison == null) return "urbain";
        String zone = maison.getZoneGeographique();
        if (zone != null && !zone.isBlank()) return zone.toLowerCase();
        String ville = maison.getVille() == null ? "" : maison.getVille().toLowerCase();
        if (ville.matches(".*(agadir|tanger|rabat).*")) return "mer";
        if (ville.matches(".*(marrakech|fes|fès|meknes|meknès).*")) return "montagne";
        return "urbain";
    }

    public String getLibellePrix(Maison maison, LocalDate debut, LocalDate fin) {
        double normal = calculerMontantNormal(maison, debut, fin);
        double saisonnier = calculerMontantSaisonnier(maison, debut, fin);
        return String.format("Prix normal: %,.0f MAD | Prix saisonnier: %,.0f MAD", normal, saisonnier);
    }

    private double roundMoney(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
