package com.houserental.dao;

import com.houserental.model.*;
import com.houserental.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PaiementDAO {
    private static PaiementDAO instance;

    public static PaiementDAO getInstance() {
        if (instance == null) instance = new PaiementDAO();
        return instance;
    }

    private Paiement mapRow(ResultSet rs) throws SQLException {
        Paiement p = new Paiement();
        p.setId(rs.getInt("id"));
        p.setIdLocation(rs.getInt("id_location"));
        p.setMontant(rs.getDouble("montant"));
        p.setMode(rs.getString("mode"));
        p.setStatut(rs.getString("statut"));
        p.setDatePaiement(rs.getString("date_paiement"));
        try { p.setNumeroTransaction(rs.getString("numero_transaction")); } catch (SQLException ignored) {}
        try { p.setIdLocataire(rs.getInt("id_locataire")); } catch (SQLException ignored) {}
        try { p.setIdProprietaire(rs.getInt("id_proprietaire")); } catch (SQLException ignored) {}
        try { p.setIdMaison(rs.getInt("id_maison")); } catch (SQLException ignored) {}
        try { p.setMontantTotal(rs.getDouble("montant_total")); } catch (SQLException ignored) {}
        try { p.setCommissionPlateforme(rs.getDouble("commission_plateforme")); } catch (SQLException ignored) {}
        try { p.setMontantProprietaire(rs.getDouble("montant_proprietaire")); } catch (SQLException ignored) {}
        try { p.setTauxCommission(rs.getDouble("taux_commission")); } catch (SQLException ignored) {}
        try { p.setCodePromo(rs.getString("code_promo")); } catch (SQLException ignored) {}
        try { p.setReduction(rs.getDouble("reduction")); } catch (SQLException ignored) {}
        try { p.setDateDebut(rs.getString("date_debut")); } catch (SQLException ignored) {}
        try { p.setDateFin(rs.getString("date_fin")); } catch (SQLException ignored) {}
        try { p.setNomLocataire(rs.getString("nom_locataire")); } catch (SQLException ignored) {}
        try { p.setNomMaison(rs.getString("nom_maison")); } catch (SQLException ignored) {}
        return p;
    }

    public Paiement enregistrerPaiement(Location loc, Maison maison, Utilisateur locataire,
                                        double montantPaye, String mode, double tauxCommission) {
        String numero = "TXN-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
            + "-" + Math.abs((int) (Math.random() * 9000 + 1000));
        double commission = roundMoney(montantPaye * tauxCommission / 100.0);
        double montantProprietaire = roundMoney(montantPaye - commission);
        String now = LocalDateTime.now().toString();

        String updateLocation = """
            UPDATE location
            SET montant_paye = montant_paye + ?,
                statut_paiement = CASE
                    WHEN (montant_paye + ?) >= montant THEN 'paye'
                    ELSE 'partiel'
                END,
                statut = CASE
                    WHEN (montant_paye + ?) >= montant THEN 'confirmée'
                    ELSE 'en_attente'
                END
            WHERE id=?
        """;
        String insertPaiement = """
            INSERT INTO paiement
                (id_location, montant, mode, statut, reference, date_paiement,
                 numero_transaction, id_locataire, id_proprietaire, id_maison,
                 montant_total, commission_plateforme, montant_proprietaire,
                 taux_commission, code_promo, reduction, date_debut, date_fin,
                 nom_locataire, nom_maison)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
        """;
        String insertCommission = """
            INSERT INTO commission
                (id_paiement, id_proprietaire, montant_paiement, taux_commission,
                 montant_commission, montant_proprietaire, date_commission)
            VALUES (?,?,?,?,?,?,datetime('now'))
        """;

        try (Connection c = DatabaseManager.getInstance().getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(updateLocation)) {
                ps.setDouble(1, montantPaye);
                ps.setDouble(2, montantPaye);
                ps.setDouble(3, montantPaye);
                ps.setInt(4, loc.getId());
                ps.executeUpdate();
            }

            int paiementId;
            try (PreparedStatement ps = c.prepareStatement(insertPaiement, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, loc.getId());
                ps.setDouble(2, montantPaye);
                ps.setString(3, mode != null ? mode : "carte");
                ps.setString(4, "paye");
                ps.setString(5, numero);
                ps.setString(6, now);
                ps.setString(7, numero);
                ps.setInt(8, locataire.getId());
                ps.setInt(9, maison.getIdProprietaire());
                ps.setInt(10, maison.getId());
                ps.setDouble(11, loc.getMontant());
                ps.setDouble(12, commission);
                ps.setDouble(13, montantProprietaire);
                ps.setDouble(14, tauxCommission);
                ps.setString(15, loc.getCodePromo());
                ps.setDouble(16, loc.getReduction());
                ps.setString(17, loc.getDateDebut() != null ? loc.getDateDebut().toString() : "");
                ps.setString(18, loc.getDateFin() != null ? loc.getDateFin().toString() : "");
                ps.setString(19, locataire.getNomComplet());
                ps.setString(20, maison.getAdresse());
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                paiementId = keys.next() ? keys.getInt(1) : 0;
            }

            try (PreparedStatement ps = c.prepareStatement(insertCommission)) {
                ps.setInt(1, paiementId);
                ps.setInt(2, maison.getIdProprietaire());
                ps.setDouble(3, montantPaye);
                ps.setDouble(4, tauxCommission);
                ps.setDouble(5, commission);
                ps.setDouble(6, montantProprietaire);
                ps.executeUpdate();
            }
            c.commit();

            Paiement p = new Paiement();
            p.setId(paiementId);
            p.setIdLocation(loc.getId());
            p.setIdLocataire(locataire.getId());
            p.setIdProprietaire(maison.getIdProprietaire());
            p.setIdMaison(maison.getId());
            p.setNumeroTransaction(numero);
            p.setNomLocataire(locataire.getNomComplet());
            p.setNomMaison(maison.getAdresse());
            p.setMode(mode != null ? mode : "carte");
            p.setStatut("paye");
            p.setDatePaiement(now);
            p.setDateDebut(loc.getDateDebut() != null ? loc.getDateDebut().toString() : "");
            p.setDateFin(loc.getDateFin() != null ? loc.getDateFin().toString() : "");
            p.setMontant(montantPaye);
            p.setMontantTotal(loc.getMontant());
            p.setCommissionPlateforme(commission);
            p.setMontantProprietaire(montantProprietaire);
            p.setTauxCommission(tauxCommission);
            p.setCodePromo(loc.getCodePromo());
            p.setReduction(loc.getReduction());
            return p;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Paiement> findAll() {
        String sql = "SELECT * FROM paiement ORDER BY date_paiement DESC, id DESC";
        return executeList(sql);
    }

    public List<Paiement> findByProprietaire(int idProprietaire) {
        String sql = "SELECT * FROM paiement WHERE id_proprietaire=? ORDER BY date_paiement DESC";
        List<Paiement> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idProprietaire);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<RevenuProprietaire> revenusParProprietaire() {
        List<RevenuProprietaire> list = new ArrayList<>();
        String sql = """
            SELECT p.id_proprietaire,
                   COALESCE(u.prenom || ' ' || u.nom, 'Proprietaire') AS nom_proprietaire,
                   COUNT(p.id) AS nb_paiements,
                   COALESCE(SUM(p.montant), 0) AS revenu_brut,
                   COALESCE(SUM(p.commission_plateforme), 0) AS commission,
                   COALESCE(SUM(p.montant_proprietaire), 0) AS revenu_net
            FROM paiement p
            LEFT JOIN utilisateur u ON u.id = p.id_proprietaire
            WHERE p.statut='paye'
            GROUP BY p.id_proprietaire
            ORDER BY revenu_net DESC
        """;
        try (Connection c = DatabaseManager.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                RevenuProprietaire r = new RevenuProprietaire();
                r.setIdProprietaire(rs.getInt("id_proprietaire"));
                r.setNomProprietaire(rs.getString("nom_proprietaire"));
                r.setNbPaiements(rs.getInt("nb_paiements"));
                r.setRevenuBrut(rs.getDouble("revenu_brut"));
                r.setCommission(rs.getDouble("commission"));
                r.setRevenuNet(rs.getDouble("revenu_net"));
                list.add(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public double getTotalCommissions() {
        String sql = "SELECT COALESCE(SUM(commission_plateforme), 0) FROM paiement WHERE statut='paye'";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private List<Paiement> executeList(String sql) {
        List<Paiement> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private double roundMoney(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
