package com.houserental.dao;

import com.houserental.model.Utilisateur;
import com.houserental.util.DatabaseManager;
import com.houserental.util.SecurityUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * UtilisateurDAO — version Pro.
 * CRUD, activation/désactivation, changement de rôle.
 */
public class UtilisateurDAO {

    private static UtilisateurDAO instance;
    public static UtilisateurDAO getInstance() {
        if (instance == null) instance = new UtilisateurDAO();
        return instance;
    }

    private Utilisateur mapRow(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("prenom"),
            rs.getString("email"),
            rs.getString("mot_de_passe"),
            rs.getString("role")
        );
        try { u.setTelephone(rs.getString("telephone")); } catch (SQLException ignored) {}
        try { u.setAvatar(rs.getString("avatar")); }       catch (SQLException ignored) {}
        try { u.setActif(rs.getInt("actif") == 1); }      catch (SQLException ignored) {}
        try { u.setStatutCompte(rs.getString("statut_compte")); } catch (SQLException ignored) {
            u.setStatutCompte(u.isActif() ? "Actif" : "Désactivé");
        }
        return u;
    }

    public Utilisateur findByEmailAndPassword(String email, String password) {
        String normalizedEmail = SecurityUtil.normalizeEmail(email);
        String sql = "SELECT * FROM utilisateur WHERE email=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, normalizedEmail);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Utilisateur u = mapRow(rs);
                if (!u.isActif() || !"Actif".equalsIgnoreCase(u.getStatutCompte())) {
                    enregistrerConnexion(u.getId(), normalizedEmail, false, "Compte " + u.getStatutCompte());
                    return null;
                }
                if (SecurityUtil.verifyPassword(password, u.getMotDePasse())) {
                    if (!SecurityUtil.isHashed(u.getMotDePasse())) {
                        changerMotDePasse(u.getId(), password);
                    }
                    enregistrerConnexion(u.getId(), normalizedEmail, true, "Connexion réussie");
                    return u;
                }
                enregistrerConnexion(u.getId(), normalizedEmail, false, "Mot de passe incorrect");
            } else {
                enregistrerConnexion(null, normalizedEmail, false, "Email inconnu");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public Utilisateur findById(int id) {
        String sql = "SELECT * FROM utilisateur WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public Utilisateur findByEmail(String email) {
        String sql = "SELECT * FROM utilisateur WHERE email=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, SecurityUtil.normalizeEmail(email));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Utilisateur> findAll() {
        List<Utilisateur> list = new ArrayList<>();
        String sql = "SELECT * FROM utilisateur ORDER BY nom";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Utilisateur> findByRole(String role) {
        List<Utilisateur> list = new ArrayList<>();
        String sql = "SELECT * FROM utilisateur WHERE role=? ORDER BY nom";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, role);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Utilisateur u) {
        String sql = "INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, role, telephone) VALUES (?,?,?,?,?,?)";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, SecurityUtil.normalizeEmail(u.getEmail()));
            ps.setString(4, SecurityUtil.isHashed(u.getMotDePasse())
                ? u.getMotDePasse()
                : SecurityUtil.hashPassword(u.getMotDePasse()));
            ps.setString(5, u.getRole() != null ? u.getRole() : "locataire");
            ps.setString(6, u.getTelephone());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Utilisateur u) {
        String sql = "UPDATE utilisateur SET nom=?, prenom=?, email=?, telephone=?, role=?, actif=?, statut_compte=?, avatar=? WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, SecurityUtil.normalizeEmail(u.getEmail()));
            ps.setString(4, u.getTelephone());
            ps.setString(5, u.getRole());
            ps.setInt(6, u.isActif() ? 1 : 0);
            ps.setString(7, u.getStatutCompte());
            ps.setString(8, u.getAvatar());
            ps.setInt(9, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean changerMotDePasse(int id, String nouveauMdp) {
        String sql = "UPDATE utilisateur SET mot_de_passe=? WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, SecurityUtil.isHashed(nouveauMdp)
                ? nouveauMdp
                : SecurityUtil.hashPassword(nouveauMdp));
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean toggleActif(int id) {
        String sql = """
            UPDATE utilisateur
            SET actif = CASE WHEN actif=1 THEN 0 ELSE 1 END,
                statut_compte = CASE WHEN actif=1 THEN 'Désactivé' ELSE 'Actif' END
            WHERE id=?
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean setStatutCompte(int id, String statut) {
        boolean actif = "Actif".equalsIgnoreCase(statut);
        String sql = "UPDATE utilisateur SET statut_compte=?, actif=? WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, actif ? 1 : 0);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateProfil(Utilisateur u) {
        String sql = "UPDATE utilisateur SET nom=?, prenom=?, email=?, telephone=?, avatar=? WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, SecurityUtil.normalizeEmail(u.getEmail()));
            ps.setString(4, u.getTelephone());
            ps.setString(5, u.getAvatar());
            ps.setInt(6, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public void enregistrerConnexion(Integer idUtilisateur, String email, boolean succes, String message) {
        String sql = "INSERT INTO historique_connexion (id_utilisateur, email, succes, message) VALUES (?,?,?,?)";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (idUtilisateur == null) ps.setNull(1, Types.INTEGER);
            else ps.setInt(1, idUtilisateur);
            ps.setString(2, SecurityUtil.normalizeEmail(email));
            ps.setInt(3, succes ? 1 : 0);
            ps.setString(4, message);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<String> historiqueConnexions(int idUtilisateur) {
        List<String> list = new ArrayList<>();
        String sql = """
            SELECT date_connexion, succes, message, email
            FROM historique_connexion
            WHERE id_utilisateur=?
            ORDER BY date_connexion DESC
            LIMIT 100
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(String.format("%s | %s | %s | %s",
                    rs.getString("date_connexion"),
                    rs.getInt("succes") == 1 ? "Réussie" : "Échec",
                    rs.getString("email"),
                    rs.getString("message")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM utilisateur WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean emailExists(String email) { return findByEmail(email) != null; }

    public int countByRole(String role) {
        String sql = "SELECT COUNT(*) FROM utilisateur WHERE role=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, role);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
