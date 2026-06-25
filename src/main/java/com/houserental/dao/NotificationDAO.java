package com.houserental.dao;

import com.houserental.model.Notification;
import com.houserental.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * NotificationDAO — gestion des notifications internes.
 */
public class NotificationDAO {

    private static NotificationDAO instance;
    public static NotificationDAO getInstance() {
        if (instance == null) instance = new NotificationDAO();
        return instance;
    }

    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getInt("id"));
        n.setIdUtilisateur(rs.getInt("id_utilisateur"));
        n.setTitre(rs.getString("titre"));
        n.setMessage(rs.getString("message"));
        n.setType(rs.getString("type"));
        n.setLue(rs.getInt("lue") == 1);
        String dc = rs.getString("date_creation");
        if (dc != null) {
            try { n.setDateCreation(LocalDateTime.parse(dc.replace(" ", "T"))); }
            catch (Exception ignored) { n.setDateCreation(LocalDateTime.now()); }
        }
        return n;
    }

    public List<Notification> findByUtilisateur(int idUtilisateur) {
        String sql = """
            SELECT * FROM notification WHERE id_utilisateur=?
            ORDER BY date_creation DESC LIMIT 50
        """;
        List<Notification> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int countNonLues(int idUtilisateur) {
        String sql = "SELECT COUNT(*) FROM notification WHERE id_utilisateur=? AND lue=0";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public boolean insert(Notification n) {
        String sql = "INSERT INTO notification (id_utilisateur, titre, message, type) VALUES (?,?,?,?)";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, n.getIdUtilisateur());
            ps.setString(2, n.getTitre());
            ps.setString(3, n.getMessage());
            ps.setString(4, n.getType());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean marquerLue(int id) {
        String sql = "UPDATE notification SET lue=1 WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean marquerToutesLues(int idUtilisateur) {
        String sql = "UPDATE notification SET lue=1 WHERE id_utilisateur=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
