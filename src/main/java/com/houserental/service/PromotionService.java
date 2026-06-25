package com.houserental.service;

import com.houserental.dao.ParametreDAO;
import com.houserental.dao.PromotionDAO;
import com.houserental.model.Promotion;
import com.houserental.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;

public class PromotionService {
    private static PromotionService instance;
    private final PromotionDAO promotionDAO = PromotionDAO.getInstance();
    private final ParametreDAO parametreDAO = ParametreDAO.getInstance();

    public static PromotionService getInstance() {
        if (instance == null) instance = new PromotionService();
        return instance;
    }

    public Result calculerReduction(int idLocataire, String codePromo, double montant, LocalDate date) {
        double pourcentage = 0;
        String codeApplique = "";
        String label = "";

        Promotion p = promotionDAO.findActiveByCode(codePromo, date);
        if (p != null) {
            pourcentage += p.getPourcentage();
            codeApplique = p.getCode();
            label = p.getDescription();
        }

        if (estClientFidele(idLocataire)) {
            double fidelite = parametreDAO.getDouble("reduction_client_fidele", 8);
            pourcentage += fidelite;
            label = label.isBlank() ? "Client fidele" : label + " + client fidele";
        }

        pourcentage = Math.min(pourcentage, 60);
        double reduction = Math.round((montant * pourcentage / 100.0) * 100.0) / 100.0;
        return new Result(reduction, pourcentage, codeApplique, label);
    }

    private boolean estClientFidele(int idLocataire) {
        String sql = "SELECT COUNT(*) FROM paiement WHERE id_locataire=? AND statut='paye'";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idLocataire);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) >= 3;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public record Result(double reduction, double pourcentage, String code, String label) {}
}
