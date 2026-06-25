package com.houserental.dao;

import com.houserental.model.Maison;
import com.houserental.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FavoriDAO {
    private static FavoriDAO instance;

    public static FavoriDAO getInstance() {
        if (instance == null) instance = new FavoriDAO();
        return instance;
    }

    public boolean isFavori(int idUtilisateur, int idMaison) {
        String sql = "SELECT COUNT(*) FROM favori WHERE id_utilisateur=? AND id_maison=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            ps.setInt(2, idMaison);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean add(int idUtilisateur, int idMaison) {
        String sql = "INSERT OR IGNORE INTO favori (id_utilisateur, id_maison) VALUES (?,?)";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            ps.setInt(2, idMaison);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean remove(int idUtilisateur, int idMaison) {
        String sql = "DELETE FROM favori WHERE id_utilisateur=? AND id_maison=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            ps.setInt(2, idMaison);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Maison> findByUtilisateur(int idUtilisateur) {
        List<Maison> list = new ArrayList<>();
        String sql = """
            SELECT id_maison FROM favori
            WHERE id_utilisateur=?
            ORDER BY date_creation DESC
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Maison m = MaisonDAO.getInstance().findById(rs.getInt("id_maison"));
                if (m != null) list.add(m);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
