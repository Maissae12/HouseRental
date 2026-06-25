package com.houserental.dao;

import com.houserental.model.Promotion;
import com.houserental.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PromotionDAO {
    private static PromotionDAO instance;

    public static PromotionDAO getInstance() {
        if (instance == null) instance = new PromotionDAO();
        return instance;
    }

    private Promotion mapRow(ResultSet rs) throws SQLException {
        Promotion p = new Promotion();
        p.setId(rs.getInt("id"));
        p.setCode(rs.getString("code"));
        p.setDescription(rs.getString("description"));
        p.setType(rs.getString("type"));
        p.setPourcentage(rs.getDouble("pourcentage"));
        p.setDateDebut(rs.getString("date_debut"));
        p.setDateFin(rs.getString("date_fin"));
        p.setActif(rs.getInt("actif") == 1);
        return p;
    }

    public List<Promotion> findAll() {
        List<Promotion> list = new ArrayList<>();
        String sql = "SELECT * FROM promotion ORDER BY actif DESC, date_creation DESC";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Promotion findActiveByCode(String code, LocalDate date) {
        if (code == null || code.isBlank()) return null;
        String sql = """
            SELECT * FROM promotion
            WHERE UPPER(code)=UPPER(?)
              AND actif=1
              AND (date_debut IS NULL OR date_debut='' OR date_debut <= ?)
              AND (date_fin IS NULL OR date_fin='' OR date_fin >= ?)
            LIMIT 1
        """;
        String d = (date != null ? date : LocalDate.now()).toString();
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code.trim());
            ps.setString(2, d);
            ps.setString(3, d);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean insert(Promotion p) {
        String sql = """
            INSERT INTO promotion (code, description, type, pourcentage, date_debut, date_fin, actif)
            VALUES (?,?,?,?,?,?,?)
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getCode());
            ps.setString(2, p.getDescription());
            ps.setString(3, p.getType() != null ? p.getType() : "code");
            ps.setDouble(4, p.getPourcentage());
            ps.setString(5, p.getDateDebut());
            ps.setString(6, p.getDateFin());
            ps.setInt(7, p.isActif() ? 1 : 0);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean toggleActif(int id) {
        String sql = "UPDATE promotion SET actif=CASE WHEN actif=1 THEN 0 ELSE 1 END WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
