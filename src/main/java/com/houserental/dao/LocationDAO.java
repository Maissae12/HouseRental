package com.houserental.dao;

import com.houserental.model.Location;
import com.houserental.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * LocationDAO — version Pro.
 * CRUD + annulation + modification + vérification de disponibilité + stats.
 */
public class LocationDAO {

    private static LocationDAO instance;

    public static LocationDAO getInstance() {
        if (instance == null) instance = new LocationDAO();
        return instance;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Mapping
    // ─────────────────────────────────────────────────────────────────────────

    private Location mapRow(ResultSet rs) throws SQLException {
        Location loc = new Location();
        loc.setId(rs.getInt("id"));
        loc.setIdMaison(rs.getInt("id_maison"));
        loc.setIdUtilisateur(rs.getInt("id_utilisateur"));
        loc.setDateDebut(LocalDate.parse(rs.getString("date_debut")));
        loc.setDateFin(LocalDate.parse(rs.getString("date_fin")));
        loc.setMontant(rs.getDouble("montant"));
        loc.setMontantPaye(rs.getDouble("montant_paye"));
        loc.setPenalite(rs.getDouble("penalite"));
        try { loc.setReduction(rs.getDouble("reduction")); } catch (SQLException ignored) {}
        try { loc.setCodePromo(rs.getString("code_promo")); } catch (SQLException ignored) {}
        loc.setStatut(rs.getString("statut"));
        loc.setStatutPaiement(rs.getString("statut_paiement"));
        String dr = rs.getString("date_reservation");
        if (dr != null && !dr.isEmpty()) {
            try { loc.setDateReservation(LocalDateTime.parse(dr.replace(" ", "T"))); }
            catch (Exception e) { loc.setDateReservation(LocalDateTime.now()); }
        }
        // Champs joints
        try { loc.setAdresseMaison(rs.getString("adresse")); }      catch (SQLException ignored) {}
        try { loc.setNomUtilisateur(rs.getString("nom_utilisateur")); } catch (SQLException ignored) {}
        try { loc.setVilleMaison(rs.getString("ville")); }           catch (SQLException ignored) {}
        return loc;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Lecture
    // ─────────────────────────────────────────────────────────────────────────

    public List<Location> findAll() {
        String sql = """
            SELECT l.*,
                   m.adresse,
                   m.ville,
                   u.prenom || ' ' || u.nom AS nom_utilisateur
            FROM location l
            JOIN maison m ON l.id_maison = m.id
            JOIN utilisateur u ON l.id_utilisateur = u.id
            ORDER BY l.id DESC
        """;
        return executeList(sql);
    }

    public List<Location> findByUtilisateur(int idUtilisateur) {
        String sql = """
            SELECT l.*,
                   m.adresse,
                   m.ville,
                   u.prenom || ' ' || u.nom AS nom_utilisateur
            FROM location l
            JOIN maison m ON l.id_maison = m.id
            JOIN utilisateur u ON l.id_utilisateur = u.id
            WHERE l.id_utilisateur = ?
            ORDER BY l.id DESC
        """;
        return executeList(sql, idUtilisateur);
    }

    public List<Location> findByMaison(int idMaison) {
        String sql = """
            SELECT l.*,
                   m.adresse,
                   m.ville,
                   u.prenom || ' ' || u.nom AS nom_utilisateur
            FROM location l
            JOIN maison m ON l.id_maison = m.id
            JOIN utilisateur u ON l.id_utilisateur = u.id
            WHERE l.id_maison = ?
            ORDER BY l.date_debut ASC
        """;
        return executeList(sql, idMaison);
    }

    public Location findById(int id) {
        String sql = """
            SELECT l.*,
                   m.adresse,
                   m.ville,
                   u.prenom || ' ' || u.nom AS nom_utilisateur
            FROM location l
            JOIN maison m ON l.id_maison = m.id
            JOIN utilisateur u ON l.id_utilisateur = u.id
            WHERE l.id = ?
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Disponibilité
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Vérifie si une maison est disponible pour les dates données.
     * Exclut les réservations annulées.
     * Optionnellement exclut une réservation par son ID (pour la modification).
     */
    public boolean isDisponible(int idMaison, LocalDate debut, LocalDate fin, Integer excludeId) {
        String sql = """
            SELECT COUNT(*) FROM location
            WHERE id_maison = ?
              AND statut != 'annulée'
              AND date_debut < ?
              AND date_fin   > ?
        """ + (excludeId != null ? " AND id != " + excludeId : "");
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMaison);
            ps.setString(2, fin.toString());
            ps.setString(3, debut.toString());
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) == 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public int insertAndReturnId(Location loc) {
        String sql = """
            INSERT INTO location
                (id_maison, id_utilisateur, date_debut, date_fin, montant,
                 montant_paye, penalite, statut, statut_paiement, date_reservation,
                 code_promo, reduction)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loc.getIdMaison());
            ps.setInt(2, loc.getIdUtilisateur());
            ps.setString(3, loc.getDateDebut().toString());
            ps.setString(4, loc.getDateFin().toString());
            ps.setDouble(5, loc.getMontant());
            ps.setDouble(6, loc.getMontantPaye());
            ps.setDouble(7, loc.getPenalite());
            ps.setString(8, loc.getStatut() != null ? loc.getStatut() : "en_attente");
            ps.setString(9, loc.getStatutPaiement() != null ? loc.getStatutPaiement() : "en_attente");
            ps.setString(10, LocalDateTime.now().toString());
            ps.setString(11, loc.getCodePromo());
            ps.setDouble(12, loc.getReduction());
            if (ps.executeUpdate() > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    /** Retourne toutes les dates réservées pour un calendrier. */
    public List<LocalDate[]> getReservedRanges(int idMaison) {
        List<LocalDate[]> ranges = new ArrayList<>();
        String sql = """
            SELECT date_debut, date_fin FROM location
            WHERE id_maison = ? AND statut != 'annulée'
            ORDER BY date_debut
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMaison);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ranges.add(new LocalDate[]{
                    LocalDate.parse(rs.getString("date_debut")),
                    LocalDate.parse(rs.getString("date_fin"))
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return ranges;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Écriture
    // ─────────────────────────────────────────────────────────────────────────

    public boolean insert(Location loc) {
        String sql = """
            INSERT INTO location
                (id_maison, id_utilisateur, date_debut, date_fin, montant,
                 montant_paye, penalite, statut, statut_paiement, date_reservation)
            VALUES (?,?,?,?,?,?,?,?,?,?)
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, loc.getIdMaison());
            ps.setInt(2, loc.getIdUtilisateur());
            ps.setString(3, loc.getDateDebut().toString());
            ps.setString(4, loc.getDateFin().toString());
            ps.setDouble(5, loc.getMontant());
            ps.setDouble(6, loc.getMontantPaye());
            ps.setDouble(7, loc.getPenalite());
            ps.setString(8, loc.getStatut() != null ? loc.getStatut() : "en_attente");
            ps.setString(9, loc.getStatutPaiement() != null ? loc.getStatutPaiement() : "en_attente");
            ps.setString(10, LocalDateTime.now().toString());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** Mise à jour des dates et montant (modification de réservation). */
    public boolean updateDates(int id, LocalDate debut, LocalDate fin, double montant) {
        String sql = "UPDATE location SET date_debut=?, date_fin=?, montant=? WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, debut.toString());
            ps.setString(2, fin.toString());
            ps.setDouble(3, montant);
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** Annule une réservation et enregistre la pénalité. */
    public boolean annuler(int id, double penalite) {
        String sql = "UPDATE location SET statut='annulée', penalite=?, statut_paiement=? WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDouble(1, penalite);
            ps.setString(2, penalite > 0 ? "remboursé_partiel" : "remboursé");
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** Enregistre un paiement (partiel ou total). */
    public boolean enregistrerPaiement(int idLocation, double montantPaye) {
        String sql = """
            UPDATE location
            SET montant_paye = montant_paye + ?,
                statut_paiement = CASE
                    WHEN (montant_paye + ?) >= montant THEN 'payé'
                    ELSE 'partiel'
                END
            WHERE id = ?
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDouble(1, montantPaye);
            ps.setDouble(2, montantPaye);
            ps.setInt(3, idLocation);
            // Enregistrer dans la table paiement
            if (ps.executeUpdate() > 0) {
                insertPaiement(c, idLocation, montantPaye);
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private void insertPaiement(Connection c, int idLocation, double montant) throws SQLException {
        String sql = "INSERT INTO paiement (id_location, montant, statut) VALUES (?,?,'payé')";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idLocation);
            ps.setDouble(2, montant);
            ps.executeUpdate();
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Statistiques
    // ─────────────────────────────────────────────────────────────────────────

    public double getTotalRevenus() {
        String sql = "SELECT COALESCE(SUM(montant_paye), 0) FROM location WHERE statut != 'annulée'";
        return querySingleDouble(sql);
    }

    public double getRevenusMois(int annee, int mois) {
        String sql = """
            SELECT COALESCE(SUM(montant_paye), 0) FROM location
            WHERE statut != 'annulée'
              AND strftime('%Y', date_reservation) = ?
              AND strftime('%m', date_reservation) = ?
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(annee));
            ps.setString(2, String.format("%02d", mois));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private List<Location> executeList(String sql, Object... args) {
        List<Location> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private double querySingleDouble(String sql) {
        try (Connection c = DatabaseManager.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
