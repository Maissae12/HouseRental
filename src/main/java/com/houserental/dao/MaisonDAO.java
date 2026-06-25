package com.houserental.dao;

import com.houserental.model.Maison;
import com.houserental.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MaisonDAO — version Pro.
 * CRUD complet + filtres avancés (équipements, ville, tri) + stats.
 */
public class MaisonDAO {

    private static MaisonDAO instance;

    public static MaisonDAO getInstance() {
        if (instance == null) instance = new MaisonDAO();
        return instance;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Mapping ResultSet → Maison
    // ─────────────────────────────────────────────────────────────────────────

    private Maison mapRow(ResultSet rs) throws SQLException {
        Maison m = new Maison();
        m.setId(rs.getInt("id"));
        m.setAdresse(rs.getString("adresse"));
        m.setVille(rs.getString("ville"));
        m.setSurface(rs.getDouble("surface"));
        m.setChambres(rs.getInt("chambres"));
        m.setSallesDeBain(rs.getInt("salles_de_bain"));
        m.setPrix(rs.getDouble("prix"));
        try { m.setTypeMaison(rs.getString("type_maison")); } catch (SQLException ignored) {}
        try { m.setZoneGeographique(rs.getString("zone_geographique")); } catch (SQLException ignored) {}
        m.setStatut(rs.getString("statut"));
        m.setDescription(rs.getString("description"));
        m.setImagePrincipale(rs.getString("image_principale"));
        m.setImages(rs.getString("images"));
        m.setLatitude(rs.getDouble("latitude"));
        m.setLongitude(rs.getDouble("longitude"));
        m.setIdProprietaire(rs.getInt("id_proprietaire"));
        // Équipements
        m.setWifi(rs.getInt("wifi") == 1);
        m.setPiscine(rs.getInt("piscine") == 1);
        m.setParking(rs.getInt("parking") == 1);
        m.setClimatisation(rs.getInt("climatisation") == 1);
        m.setTv(rs.getInt("tv") == 1);
        m.setCuisine(rs.getInt("cuisine") == 1);
        m.setBalcon(rs.getInt("balcon") == 1);
        m.setAscenseur(rs.getInt("ascenseur") == 1);
        // Règles
        m.setNonFumeur(rs.getInt("non_fumeur") == 1);
        m.setAnimauxInterdits(rs.getInt("animaux_interdits") == 1);
        m.setPasDeFete(rs.getInt("pas_de_fete") == 1);
        // Note moyenne (si la colonne existe dans la requête)
        try {
            m.setNoteMoyenne(rs.getDouble("note_moyenne"));
            m.setNbAvis(rs.getInt("nb_avis"));
        } catch (SQLException ignored) {}
        return m;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Lecture
    // ─────────────────────────────────────────────────────────────────────────

    public List<Maison> findAll() {
        String sql = """
            SELECT m.*,
                   COALESCE(AVG(a.note), 0) AS note_moyenne,
                   COUNT(a.id)              AS nb_avis
            FROM maison m
            LEFT JOIN avis a ON a.id_maison = m.id
            GROUP BY m.id
            ORDER BY m.id DESC
        """;
        return executeQuery(sql);
    }

    public List<Maison> findDisponibles() {
        String sql = """
            SELECT m.*,
                   COALESCE(AVG(a.note), 0) AS note_moyenne,
                   COUNT(a.id)              AS nb_avis
            FROM maison m
            LEFT JOIN avis a ON a.id_maison = m.id
            WHERE m.statut = 'disponible'
            GROUP BY m.id
            ORDER BY m.id DESC
        """;
        return executeQuery(sql);
    }

    public Maison findById(int id) {
        String sql = """
            SELECT m.*,
                   COALESCE(AVG(a.note), 0) AS note_moyenne,
                   COUNT(a.id)              AS nb_avis
            FROM maison m
            LEFT JOIN avis a ON a.id_maison = m.id
            WHERE m.id = ?
            GROUP BY m.id
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Maison> findByProprietaire(int idProprietaire) {
        String sql = """
            SELECT m.*,
                   COALESCE(AVG(a.note), 0) AS note_moyenne,
                   COUNT(a.id)              AS nb_avis
            FROM maison m
            LEFT JOIN avis a ON a.id_maison = m.id
            WHERE m.id_proprietaire = ?
            GROUP BY m.id
            ORDER BY m.id DESC
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idProprietaire);
            ResultSet rs = ps.executeQuery();
            List<Maison> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        } catch (SQLException e) { e.printStackTrace(); return List.of(); }
    }

    /**
     * Recherche avancée avec tous les filtres et tri.
     *
     * @param statut       filtre statut ("Tous" = pas de filtre)
     * @param ville        filtre ville (vide = tous)
     * @param adresse      filtre adresse (LIKE)
     * @param prixMin      prix minimum (null = aucun)
     * @param prixMax      prix maximum (null = aucun)
     * @param chambresMin  chambres minimum (null = aucun)
     * @param wifi         true = filtre WiFi requis
     * @param piscine      true = filtre Piscine requise
     * @param parking      true = filtre Parking requis
     * @param clim         true = filtre Clim requise
     * @param tri          "prix_asc" | "prix_desc" | "note" | "recent"
     */
    public List<Maison> findByFilters(
            String statut, String ville, String adresse,
            Double prixMin, Double prixMax, Integer chambresMin,
            boolean wifi, boolean piscine, boolean parking, boolean clim,
            String tri) {

        StringBuilder sql = new StringBuilder("""
            SELECT m.*,
                   COALESCE(AVG(a.note), 0) AS note_moyenne,
                   COUNT(a.id)              AS nb_avis
            FROM maison m
            LEFT JOIN avis a ON a.id_maison = m.id
            WHERE 1=1
        """);
        List<Object> params = new ArrayList<>();

        if (statut != null && !statut.isEmpty() && !statut.equals("Tous")) {
            sql.append(" AND m.statut = ?");  params.add(statut);
        }
        if (ville != null && !ville.isEmpty() && !ville.equals("Toutes")) {
            sql.append(" AND LOWER(m.ville) = ?"); params.add(ville.toLowerCase());
        }
        if (adresse != null && !adresse.isEmpty()) {
            sql.append(" AND (LOWER(m.adresse) LIKE ? OR LOWER(m.ville) LIKE ?)");
            String like = "%" + adresse.toLowerCase() + "%";
            params.add(like); params.add(like);
        }
        if (prixMin != null) { sql.append(" AND m.prix >= ?"); params.add(prixMin); }
        if (prixMax != null) { sql.append(" AND m.prix <= ?"); params.add(prixMax); }
        if (chambresMin != null && chambresMin > 0) {
            sql.append(" AND m.chambres >= ?"); params.add(chambresMin);
        }
        if (wifi)    { sql.append(" AND m.wifi = 1"); }
        if (piscine) { sql.append(" AND m.piscine = 1"); }
        if (parking) { sql.append(" AND m.parking = 1"); }
        if (clim)    { sql.append(" AND m.climatisation = 1"); }

        sql.append(" GROUP BY m.id");

        // Tri
        sql.append(switch (tri == null ? "" : tri) {
            case "prix_asc"  -> " ORDER BY m.prix ASC";
            case "prix_desc" -> " ORDER BY m.prix DESC";
            case "note"      -> " ORDER BY note_moyenne DESC, nb_avis DESC";
            default          -> " ORDER BY m.id DESC";
        });

        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            ResultSet rs = ps.executeQuery();
            List<Maison> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        } catch (SQLException e) { e.printStackTrace(); return List.of(); }
    }

    /** Compatibilité ancienne signature (AdminDashboard). */
    public List<Maison> findByFilters(String statut, String adresse, Double prixMin, Double prixMax) {
        return findByFilters(statut, null, adresse, prixMin, prixMax, null, false, false, false, false, "recent");
    }

    /** Liste des villes distinctes pour le filtre. */
    public List<String> findVilles() {
        List<String> villes = new ArrayList<>();
        String sql = "SELECT DISTINCT ville FROM maison WHERE ville IS NOT NULL AND ville != '' ORDER BY ville";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) villes.add(rs.getString(1));
        } catch (SQLException e) { e.printStackTrace(); }
        return villes;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Écriture
    // ─────────────────────────────────────────────────────────────────────────

    public boolean insert(Maison m) {
        String sql = """
            INSERT INTO maison
                (adresse, ville, surface, chambres, salles_de_bain, prix, statut, description,
                 image_principale, images, latitude, longitude, id_proprietaire,
                 type_maison, zone_geographique,
                 wifi, piscine, parking, climatisation, tv, cuisine, balcon, ascenseur,
                 non_fumeur, animaux_interdits, pas_de_fete)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bindMaison(ps, m);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Maison m) {
        String sql = """
            UPDATE maison SET
                adresse=?, ville=?, surface=?, chambres=?, salles_de_bain=?, prix=?,
                statut=?, description=?, image_principale=?, images=?,
                latitude=?, longitude=?, id_proprietaire=?,
                type_maison=?, zone_geographique=?,
                wifi=?, piscine=?, parking=?, climatisation=?, tv=?, cuisine=?,
                balcon=?, ascenseur=?, non_fumeur=?, animaux_interdits=?, pas_de_fete=?
            WHERE id=?
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bindMaison(ps, m);
            ps.setInt(27, m.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateStatut(int id, String statut) {
        String sql = "UPDATE maison SET statut=? WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM maison WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private void bindMaison(PreparedStatement ps, Maison m) throws SQLException {
        ps.setString(1, m.getAdresse());
        ps.setString(2, m.getVille() != null ? m.getVille() : "");
        ps.setDouble(3, m.getSurface());
        ps.setInt(4, m.getChambres());
        ps.setInt(5, m.getSallesDeBain());
        ps.setDouble(6, m.getPrix());
        ps.setString(7, m.getStatut() != null ? m.getStatut() : "disponible");
        ps.setString(8, m.getDescription());
        ps.setString(9, m.getImagePrincipale());
        ps.setString(10, m.getImages());
        ps.setDouble(11, m.getLatitude());
        ps.setDouble(12, m.getLongitude());
        ps.setInt(13, m.getIdProprietaire() > 0 ? m.getIdProprietaire() : 1);
        ps.setString(14, m.getTypeMaison() != null ? m.getTypeMaison() : "maison");
        ps.setString(15, m.getZoneGeographique() != null ? m.getZoneGeographique() : "urbain");
        ps.setInt(16, m.isWifi() ? 1 : 0);
        ps.setInt(17, m.isPiscine() ? 1 : 0);
        ps.setInt(18, m.isParking() ? 1 : 0);
        ps.setInt(19, m.isClimatisation() ? 1 : 0);
        ps.setInt(20, m.isTv() ? 1 : 0);
        ps.setInt(21, m.isCuisine() ? 1 : 0);
        ps.setInt(22, m.isBalcon() ? 1 : 0);
        ps.setInt(23, m.isAscenseur() ? 1 : 0);
        ps.setInt(24, m.isNonFumeur() ? 1 : 0);
        ps.setInt(25, m.isAnimauxInterdits() ? 1 : 0);
        ps.setInt(26, m.isPasDeFete() ? 1 : 0);
    }

    private List<Maison> executeQuery(String sql) {
        List<Maison> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
