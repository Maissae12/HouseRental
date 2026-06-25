package com.houserental.dao;

import com.houserental.model.TarifSaisonnier;
import com.houserental.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TarifSaisonnierDAO {
    private static TarifSaisonnierDAO instance;

    public static TarifSaisonnierDAO getInstance() {
        if (instance == null) instance = new TarifSaisonnierDAO();
        return instance;
    }

    private TarifSaisonnier mapRow(ResultSet rs) throws SQLException {
        TarifSaisonnier t = new TarifSaisonnier();
        t.setId(rs.getInt("id"));
        t.setSaison(rs.getString("saison"));
        t.setZoneCible(rs.getString("zone_cible"));
        t.setPourcentage(rs.getDouble("pourcentage"));
        t.setActif(rs.getInt("actif") == 1);
        return t;
    }

    public List<TarifSaisonnier> findAll() {
        List<TarifSaisonnier> list = new ArrayList<>();
        String sql = "SELECT * FROM tarif_saisonnier ORDER BY id";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public TarifSaisonnier findBySaison(String saison) {
        String sql = "SELECT * FROM tarif_saisonnier WHERE saison=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, saison);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public double getPourcentage(String saison, String zoneMaison) {
        TarifSaisonnier t = findBySaison(saison);
        if (t == null || !t.isActif()) return 0;
        String cible = t.getZoneCible() == null ? "toutes" : t.getZoneCible().toLowerCase();
        String zone = zoneMaison == null ? "" : zoneMaison.toLowerCase();
        if ("toutes".equals(cible) || cible.equals(zone)) return t.getPourcentage();
        return 0;
    }

    public boolean save(String saison, String zoneCible, double pourcentage, boolean actif) {
        String sql = """
            INSERT INTO tarif_saisonnier (saison, zone_cible, pourcentage, actif, date_modification)
            VALUES (?,?,?,?,datetime('now'))
            ON CONFLICT(saison) DO UPDATE SET
                zone_cible=excluded.zone_cible,
                pourcentage=excluded.pourcentage,
                actif=excluded.actif,
                date_modification=datetime('now')
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, saison);
            ps.setString(2, zoneCible);
            ps.setDouble(3, pourcentage);
            ps.setInt(4, actif ? 1 : 0);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
