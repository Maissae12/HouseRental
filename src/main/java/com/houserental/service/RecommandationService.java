package com.houserental.service;

import com.houserental.dao.LocationDAO;
import com.houserental.dao.MaisonDAO;
import com.houserental.model.Location;
import com.houserental.model.Maison;

import java.util.Comparator;
import java.util.List;

public class RecommandationService {
    private static RecommandationService instance;
    private final MaisonDAO maisonDAO = MaisonDAO.getInstance();
    private final LocationDAO locationDAO = LocationDAO.getInstance();

    public static RecommandationService getInstance() {
        if (instance == null) instance = new RecommandationService();
        return instance;
    }

    public List<Maison> recommander(Maison reference, int idUtilisateur, int limit) {
        List<Integer> dejaReservees = locationDAO.findByUtilisateur(idUtilisateur).stream()
            .map(Location::getIdMaison)
            .toList();

        return maisonDAO.findDisponibles().stream()
            .filter(m -> reference == null || m.getId() != reference.getId())
            .sorted(Comparator.comparingDouble(m -> score(reference, m, dejaReservees)))
            .limit(limit)
            .toList();
    }

    private double score(Maison ref, Maison candidate, List<Integer> historique) {
        if (ref == null) {
            return historique.contains(candidate.getId()) ? 0 : 1;
        }
        double score = 0;
        score += Math.abs(ref.getPrix() - candidate.getPrix()) / Math.max(1, ref.getPrix());
        if (!equals(ref.getVille(), candidate.getVille())) score += 0.8;
        if (!equals(ref.getTypeMaison(), candidate.getTypeMaison())) score += 0.5;
        if (!equals(ref.getZoneGeographique(), candidate.getZoneGeographique())) score += 0.4;
        if (historique.contains(candidate.getId())) score -= 0.4;
        return score;
    }

    private boolean equals(String a, String b) {
        return (a == null ? "" : a).equalsIgnoreCase(b == null ? "" : b);
    }
}
