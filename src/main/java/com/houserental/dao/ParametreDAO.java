package com.houserental.dao;

import com.houserental.util.DatabaseManager;

import java.sql.*;

public class ParametreDAO {
    private static ParametreDAO instance;

    public static ParametreDAO getInstance() {
        if (instance == null) instance = new ParametreDAO();
        return instance;
    }

    public String getValue(String key, String defaultValue) {
        String sql = "SELECT valeur FROM app_parametre WHERE cle=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, key);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return defaultValue;
    }

    public double getDouble(String key, double defaultValue) {
        try { return Double.parseDouble(getValue(key, String.valueOf(defaultValue))); }
        catch (Exception e) { return defaultValue; }
    }

    public int getInt(String key, int defaultValue) {
        try { return Integer.parseInt(getValue(key, String.valueOf(defaultValue))); }
        catch (Exception e) { return defaultValue; }
    }

    public boolean setValue(String key, String value, String description) {
        String sql = """
            INSERT INTO app_parametre (cle, valeur, description, date_modification)
            VALUES (?,?,?,datetime('now'))
            ON CONFLICT(cle) DO UPDATE SET
                valeur=excluded.valeur,
                description=excluded.description,
                date_modification=datetime('now')
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.setString(3, description);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
