package com.houserental.service;

import com.houserental.model.Location;
import com.houserental.model.Maison;
import com.houserental.model.Utilisateur;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * ExcelService — export des données en fichiers Excel (.xlsx) via Apache POI.
 *
 * Feuilles disponibles :
 *  - Maisons
 *  - Réservations / Locations
 *  - Utilisateurs
 *  - Rapport mensuel
 */
public class ExcelService {

    private static ExcelService instance;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static ExcelService getInstance() {
        if (instance == null) instance = new ExcelService();
        return instance;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Export Maisons
    // ─────────────────────────────────────────────────────────────────────────

    public String exportMaisons(List<Maison> maisons, String outputPath) throws Exception {
        String path = outputPath + "/maisons_export_" + System.currentTimeMillis() + ".xlsx";

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Maisons");
            sheet.setColumnWidth(0, 5 * 256);
            sheet.setColumnWidth(1, 30 * 256);
            sheet.setColumnWidth(2, 15 * 256);
            sheet.setColumnWidth(3, 10 * 256);
            sheet.setColumnWidth(4, 10 * 256);
            sheet.setColumnWidth(5, 12 * 256);
            sheet.setColumnWidth(6, 12 * 256);
            sheet.setColumnWidth(7, 15 * 256);
            sheet.setColumnWidth(8, 30 * 256);

            // Titre
            addSheetTitle(wb, sheet, "Rapport des Maisons — HouseRental Pro", 9);

            // En-têtes
            CellStyle headerStyle = createHeaderStyle(wb);
            String[] headers = {"ID","Adresse","Ville","Surface","Chambres","Prix/mois","Statut","Note","Équipements"};
            Row hRow = sheet.createRow(2);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(headerStyle);
            }

            // Données
            CellStyle dataStyle = createDataStyle(wb);
            CellStyle altStyle  = createAltStyle(wb);
            CellStyle numStyle  = createNumStyle(wb);
            CellStyle prixStyle = createPrixStyle(wb);

            int rowNum = 3;
            for (Maison m : maisons) {
                Row row = sheet.createRow(rowNum);
                CellStyle base = rowNum % 2 == 0 ? altStyle : dataStyle;

                createCell(row, 0, m.getId(), numStyle);
                createCell(row, 1, m.getAdresse(), base);
                createCell(row, 2, m.getVille() != null ? m.getVille() : "", base);
                createCell(row, 3, m.getSurface() + " m²", base);
                createCell(row, 4, m.getChambres(), numStyle);
                createCell(row, 5, m.getPrix(), prixStyle);
                createCell(row, 6, m.getStatut(), createStatutStyle(wb, m.getStatut()));
                createCell(row, 7, String.format("%.1f ★", m.getNoteMoyenne()), base);
                createCell(row, 8, m.getEquipementsIcons(), base);
                rowNum++;
            }

            // Filtre auto
            sheet.setAutoFilter(new CellRangeAddress(2, rowNum - 1, 0, headers.length - 1));

            try (FileOutputStream fos = new FileOutputStream(path)) {
                wb.write(fos);
            }
        }
        return path;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Export Réservations
    // ─────────────────────────────────────────────────────────────────────────

    public String exportLocations(List<Location> locations, String outputPath) throws Exception {
        String path = outputPath + "/reservations_export_" + System.currentTimeMillis() + ".xlsx";

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Réservations");
            sheet.setColumnWidth(0, 6 * 256);
            sheet.setColumnWidth(1, 30 * 256);
            sheet.setColumnWidth(2, 20 * 256);
            sheet.setColumnWidth(3, 12 * 256);
            sheet.setColumnWidth(4, 12 * 256);
            sheet.setColumnWidth(5, 8 * 256);
            sheet.setColumnWidth(6, 15 * 256);
            sheet.setColumnWidth(7, 15 * 256);
            sheet.setColumnWidth(8, 12 * 256);
            sheet.setColumnWidth(9, 15 * 256);

            addSheetTitle(wb, sheet, "Rapport des Réservations — HouseRental Pro", 10);

            CellStyle headerStyle = createHeaderStyle(wb);
            String[] headers = {"ID","Maison","Locataire","Début","Fin","Jours","Montant","Payé","Statut","Paiement"};
            Row hRow = sheet.createRow(2);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(headerStyle);
            }

            CellStyle dataStyle  = createDataStyle(wb);
            CellStyle altStyle   = createAltStyle(wb);
            CellStyle numStyle   = createNumStyle(wb);
            CellStyle prixStyle  = createPrixStyle(wb);
            CellStyle dateStyle  = createDateStyle(wb);

            int rowNum = 3;
            double totalMontant = 0, totalPaye = 0;

            for (Location loc : locations) {
                Row row = sheet.createRow(rowNum);
                CellStyle base = rowNum % 2 == 0 ? altStyle : dataStyle;

                createCell(row, 0, loc.getId(), numStyle);
                createCell(row, 1, loc.getAdresseMaison() != null ? loc.getAdresseMaison() : "", base);
                createCell(row, 2, loc.getNomUtilisateur() != null ? loc.getNomUtilisateur() : "", base);
                createCellDate(row, 3, loc.getDateDebut(), dateStyle);
                createCellDate(row, 4, loc.getDateFin(), dateStyle);
                createCell(row, 5, loc.getNbJours(), numStyle);
                createCell(row, 6, loc.getMontant(), prixStyle);
                createCell(row, 7, loc.getMontantPaye(), prixStyle);
                createCell(row, 8, loc.getStatut(), createStatutStyle(wb, loc.getStatut()));
                createCell(row, 9, loc.getStatutPaiement(), base);

                totalMontant += loc.getMontant();
                totalPaye    += loc.getMontantPaye();
                rowNum++;
            }

            // Ligne totaux
            Row totalRow = sheet.createRow(rowNum + 1);
            CellStyle totalStyle = createTotalStyle(wb);
            createCell(totalRow, 0, "TOTAL", totalStyle);
            for (int i = 1; i < 6; i++) totalRow.createCell(i).setCellStyle(totalStyle);
            createCell(totalRow, 6, totalMontant, createPrixTotalStyle(wb));
            createCell(totalRow, 7, totalPaye, createPrixTotalStyle(wb));

            sheet.setAutoFilter(new CellRangeAddress(2, rowNum - 1, 0, headers.length - 1));

            try (FileOutputStream fos = new FileOutputStream(path)) {
                wb.write(fos);
            }
        }
        return path;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Export Utilisateurs
    // ─────────────────────────────────────────────────────────────────────────

    public String exportUtilisateurs(List<Utilisateur> utilisateurs, String outputPath) throws Exception {
        String path = outputPath + "/utilisateurs_export_" + System.currentTimeMillis() + ".xlsx";

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Utilisateurs");
            sheet.setColumnWidth(0, 6 * 256);
            sheet.setColumnWidth(1, 20 * 256);
            sheet.setColumnWidth(2, 25 * 256);
            sheet.setColumnWidth(3, 15 * 256);
            sheet.setColumnWidth(4, 15 * 256);

            addSheetTitle(wb, sheet, "Liste des Utilisateurs — HouseRental Pro", 5);

            CellStyle hs = createHeaderStyle(wb);
            String[] headers = {"ID","Nom complet","Email","Rôle","Téléphone"};
            Row hRow = sheet.createRow(2);
            for (int i = 0; i < headers.length; i++) {
                Cell c = hRow.createCell(i); c.setCellValue(headers[i]); c.setCellStyle(hs);
            }

            CellStyle dataStyle = createDataStyle(wb);
            CellStyle altStyle  = createAltStyle(wb);
            CellStyle numStyle  = createNumStyle(wb);

            int rowNum = 3;
            for (Utilisateur u : utilisateurs) {
                Row row = sheet.createRow(rowNum);
                CellStyle base = rowNum % 2 == 0 ? altStyle : dataStyle;
                createCell(row, 0, u.getId(), numStyle);
                createCell(row, 1, u.getNomComplet(), base);
                createCell(row, 2, u.getEmail(), base);
                createCell(row, 3, u.getRole(), base);
                createCell(row, 4, u.getTelephone() != null ? u.getTelephone() : "—", base);
                rowNum++;
            }

            try (FileOutputStream fos = new FileOutputStream(path)) {
                wb.write(fos);
            }
        }
        return path;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Helpers styles
    // ─────────────────────────────────────────────────────────────────────────

    private void addSheetTitle(XSSFWorkbook wb, XSSFSheet sheet, String title, int cols) {
        Row row = sheet.createRow(0);
        row.setHeightInPoints(30);
        Cell cell = row.createCell(0);
        cell.setCellValue(title);
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(new XSSFColor(new byte[]{(byte)0xFF, (byte)0x38, (byte)0x5C}, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        cell.setCellStyle(style);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, cols - 1));
    }

    private CellStyle createHeaderStyle(XSSFWorkbook wb) {
        CellStyle s = wb.createCellStyle();
        Font f = wb.createFont(); f.setBold(true); f.setColor(IndexedColors.WHITE.getIndex());
        s.setFont(f);
        s.setFillForegroundColor(new XSSFColor(new byte[]{0x2C, 0x3E, 0x50}, null));
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        s.setBorderBottom(BorderStyle.THIN);
        s.setAlignment(HorizontalAlignment.CENTER);
        return s;
    }

    private CellStyle createDataStyle(XSSFWorkbook wb) {
        CellStyle s = wb.createCellStyle();
        s.setBorderBottom(BorderStyle.HAIR);
        s.setBorderRight(BorderStyle.HAIR);
        return s;
    }

    private CellStyle createAltStyle(XSSFWorkbook wb) {
        CellStyle s = createDataStyle(wb);
        s.setFillForegroundColor(new XSSFColor(new byte[]{(byte)0xF8, (byte)0xF9, (byte)0xFA}, null));
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return s;
    }

    private CellStyle createNumStyle(XSSFWorkbook wb) {
        CellStyle s = createDataStyle(wb);
        s.setAlignment(HorizontalAlignment.CENTER);
        return s;
    }

    private CellStyle createPrixStyle(XSSFWorkbook wb) {
        CellStyle s = createDataStyle(wb);
        DataFormat df = wb.createDataFormat();
        s.setDataFormat(df.getFormat("#,##0.00\" MAD\""));
        s.setAlignment(HorizontalAlignment.RIGHT);
        return s;
    }

    private CellStyle createPrixTotalStyle(XSSFWorkbook wb) {
        CellStyle s = createPrixStyle(wb);
        Font f = wb.createFont(); f.setBold(true);
        s.setFont(f);
        s.setFillForegroundColor(new XSSFColor(new byte[]{(byte)0xFF, (byte)0xF3, (byte)0xCD}, null));
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return s;
    }

    private CellStyle createDateStyle(XSSFWorkbook wb) {
        CellStyle s = createDataStyle(wb);
        s.setAlignment(HorizontalAlignment.CENTER);
        return s;
    }

    private CellStyle createTotalStyle(XSSFWorkbook wb) {
        CellStyle s = wb.createCellStyle();
        Font f = wb.createFont(); f.setBold(true);
        s.setFont(f);
        s.setFillForegroundColor(new XSSFColor(new byte[]{(byte)0xDE, (byte)0xE2, (byte)0xE6}, null));
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return s;
    }

    private CellStyle createStatutStyle(XSSFWorkbook wb, String statut) {
        CellStyle s = createDataStyle(wb);
        s.setAlignment(HorizontalAlignment.CENTER);
        // On crée une XSSFFont (sous-type de Font) pour accéder à setColor(XSSFColor)
        XSSFFont f = wb.createFont();
        f.setBold(true);
        byte[] color = switch (statut == null ? "" : statut.toLowerCase()) {
            case "disponible", "confirmée", "payé"           ->
                new byte[]{(byte)0x27, (byte)0xAE, (byte)0x60};  // vert
            case "annulée", "échoué", "hors_service"         ->
                new byte[]{(byte)0xE7, (byte)0x4C, (byte)0x3C};  // rouge
            case "maintenance", "en_attente", "partiel"      ->
                new byte[]{(byte)0xF3, (byte)0x9C, (byte)0x12};  // orange
            default -> new byte[]{0x44, 0x44, 0x44};              // gris
        };
        // XSSFFont.setColor(XSSFColor) — signature correcte
        f.setColor(new XSSFColor(color, null));
        s.setFont(f);
        return s;
    }

    private void createCell(Row row, int col, Object val, CellStyle style) {
        Cell cell = row.createCell(col);
        if (val instanceof Number) {
            cell.setCellValue(((Number) val).doubleValue());
        } else {
            cell.setCellValue(val != null ? val.toString() : "");
        }
        if (style != null) cell.setCellStyle(style);
    }

    private void createCellDate(Row row, int col, LocalDate date, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(date != null ? date.format(FMT) : "");
        if (style != null) cell.setCellStyle(style);
    }
}
