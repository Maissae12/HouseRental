package com.houserental.dao;

import com.houserental.model.Avis;
import com.houserental.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * AvisDAO — gestion complète des avis / notes.
 */
public class AvisDAO {

    private static AvisDAO instance;
    public static AvisDAO getInstance() {
        if (instance == null) instance = new AvisDAO();
        return instance;
    }

    private Avis mapRow(ResultSet rs) throws SQLException {
        Avis a = new Avis(
            rs.getInt("id"),
            rs.getInt("id_maison"),
            rs.getInt("id_utilisateur"),
            rs.getInt("note"),
            rs.getString("commentaire"),
            LocalDate.parse(rs.getString("date_avis"))
        );
        try { a.setNomUtilisateur(rs.getString("nom_utilisateur")); } catch (SQLException ignored) {}
        try { a.setAdresseMaison(rs.getString("adresse")); }          catch (SQLException ignored) {}
        return a;
    }

    public List<Avis> findByMaison(int idMaison) {
        String sql = """
            SELECT a.*, u.prenom || ' ' || u.nom AS nom_utilisateur, m.adresse
            FROM avis a
            JOIN utilisateur u ON a.id_utilisateur = u.id
            JOIN maison m ON a.id_maison = m.id
            WHERE a.id_maison = ?
            ORDER BY a.date_avis DESC
        """;
        List<Avis> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMaison);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Avis> findByUtilisateur(int idUtilisateur) {
        String sql = """
            SELECT a.*, u.prenom || ' ' || u.nom AS nom_utilisateur, m.adresse
            FROM avis a
            JOIN utilisateur u ON a.id_utilisateur = u.id
            JOIN maison m ON a.id_maison = m.id
            WHERE a.id_utilisateur = ?
            ORDER BY a.date_avis DESC
        """;
        List<Avis> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public double getNoteMoyenne(int idMaison) {
        String sql = "SELECT COALESCE(AVG(note), 0) FROM avis WHERE id_maison = ?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMaison);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public boolean hasAlreadyReviewed(int idMaison, int idUtilisateur) {
        String sql = "SELECT COUNT(*) FROM avis WHERE id_maison=? AND id_utilisateur=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMaison);
            ps.setInt(2, idUtilisateur);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean insert(Avis avis) {
        String sql = "INSERT OR IGNORE INTO avis (id_maison, id_utilisateur, note, commentaire, date_avis) VALUES (?,?,?,?,?)";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, avis.getIdMaison());
            ps.setInt(2, avis.getIdUtilisateur());
            ps.setInt(3, avis.getNote());
            ps.setString(4, avis.getCommentaire());
            ps.setString(5, (avis.getDateAvis() != null ? avis.getDateAvis() : LocalDate.now()).toString());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM avis WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
