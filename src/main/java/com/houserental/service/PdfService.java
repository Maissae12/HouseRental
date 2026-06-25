package com.houserental.service;

import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.houserental.dao.MaisonDAO;
import com.houserental.dao.UtilisateurDAO;
import com.houserental.model.Location;
import com.houserental.model.Maison;
import com.houserental.model.Utilisateur;   // ← import correct
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.draw.LineSeparator;

/**
 * PdfService — génération automatique de documents PDF avec iText.
 *
 * Documents disponibles :
 *  - Contrat de location
 *  - Facture
 *  - Reçu de paiement
 */
public class PdfService {

    private static PdfService instance;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final BaseColor PRIMARY   = new BaseColor(0xFF, 0x38, 0x5C); // Rouge HouseRental
    private static final BaseColor DARK      = new BaseColor(0x2C, 0x3E, 0x50);
    private static final BaseColor LIGHT_BG  = new BaseColor(0xF8, 0xF9, 0xFA);
    private static final BaseColor BORDER    = new BaseColor(0xDE, 0xE2, 0xE6);

    public static PdfService getInstance() {
        if (instance == null) instance = new PdfService();
        return instance;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Contrat de location
    // ─────────────────────────────────────────────────────────────────────────
    public String genererContrat(Location loc, String outputPath) throws Exception {
        Maison m = MaisonDAO.getInstance().findById(loc.getIdMaison());
        Utilisateur u = UtilisateurDAO.getInstance().findById(loc.getIdUtilisateur());
        if (m == null || u == null) throw new IllegalArgumentException("Données introuvables.");

        String path = outputPath + "/contrat_" + loc.getId() + "_" + System.currentTimeMillis() + ".pdf";
        Document doc = new Document(PageSize.A4, 50, 50, 70, 70);
        PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(path));
        writer.setPageEvent(new HeaderFooterEvent("Contrat de Location N°" + loc.getId()));
        doc.open();

        // En-tête
        addHeader(doc, "CONTRAT DE LOCATION", "N° " + loc.getId());

        // Parties
        addSectionTitle(doc, "1. PARTIES DU CONTRAT");
        addInfoTable(doc, new String[][]{
            {"Bailleur (Propriétaire)", "HouseRental Pro — Agence Immobilière"},
            {"Locataire", u.getNomComplet()},
            {"Email locataire", u.getEmail()},
            {"Téléphone locataire", u.getTelephone() != null ? u.getTelephone() : "—"},
        });

        addSectionTitle(doc, "2. BIEN LOUÉ");
        addInfoTable(doc, new String[][]{
            {"Adresse du bien", m.getAdresse()},
            {"Ville", m.getVille() != null ? m.getVille() : "—"},
            {"Surface", m.getSurface() + " m²"},
            {"Nombre de chambres", String.valueOf(m.getChambres())},
            {"Équipements", m.getEquipementsIcons().isEmpty() ? "—" : m.getEquipementsIcons()},
        });

        addSectionTitle(doc, "3. CONDITIONS DE LOCATION");
        addInfoTable(doc, new String[][]{
            {"Date de début", loc.getDateDebut().format(FMT)},
            {"Date de fin", loc.getDateFin().format(FMT)},
            {"Durée", loc.getNbJours() + " jours"},
            {"Loyer mensuel", String.format("%,.0f MAD", m.getPrix())},
            {"Montant total", String.format("%,.2f MAD", loc.getMontant())},
            {"Montant payé", String.format("%,.2f MAD", loc.getMontantPaye())},
            {"Restant dû", String.format("%,.2f MAD", loc.getMontantRestant())},
            {"Statut paiement", loc.getStatutPaiement()},
        });

        addSectionTitle(doc, "4. RÈGLES ET CONDITIONS");
        addParagraph(doc,
            "Le locataire s'engage à :\n" +
            "• Utiliser le bien en bon père de famille\n" +
            (m.isNonFumeur() ? "• Ne pas fumer dans le logement\n" : "") +
            (m.isAnimauxInterdits() ? "• Ne pas introduire d'animaux domestiques\n" : "") +
            (m.isPasDeFete() ? "• Ne pas organiser de fêtes ou rassemblements\n" : "") +
            "• Restituer le bien en bon état\n" +
            "• Prévenir le bailleur de tout sinistre dans les 48h"
        );

        addSectionTitle(doc, "5. PÉNALITÉS D'ANNULATION");
        addParagraph(doc,
            "• Annulation > 7 jours avant l'arrivée : aucune pénalité\n" +
            "• Annulation entre 3 et 7 jours avant l'arrivée : 20% du montant total\n" +
            "• Annulation entre 1 et 3 jours avant l'arrivée : 50% du montant total\n" +
            "• Annulation < 24h avant l'arrivée : 100% du montant total"
        );

        addSectionTitle(doc, "6. SIGNATURES");
        addSignatureSection(doc);

        doc.close();
        return path;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Facture
    // ─────────────────────────────────────────────────────────────────────────

    public String genererFacture(Location loc, String outputPath) throws Exception {
        Maison m = MaisonDAO.getInstance().findById(loc.getIdMaison());
        Utilisateur u = UtilisateurDAO.getInstance().findById(loc.getIdUtilisateur());
        if (m == null || u == null) throw new IllegalArgumentException("Données introuvables.");

        String path = outputPath + "/facture_" + loc.getId() + ".pdf";
        Document doc = new Document(PageSize.A4, 50, 50, 70, 70);
        PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(path));
        writer.setPageEvent(new HeaderFooterEvent("Facture N°" + loc.getId()));
        doc.open();

        addHeader(doc, "FACTURE", "N° FAC-" + String.format("%05d", loc.getId()));

        // Infos client
        addSectionTitle(doc, "FACTURER À");
        addParagraph(doc, u.getNomComplet() + "\n" + u.getEmail() +
            (u.getTelephone() != null ? "\n" + u.getTelephone() : ""));

        addSectionTitle(doc, "DÉTAILS DE LA LOCATION");

        // Tableau détaillé
        PdfPTable table = new PdfPTable(new float[]{4, 1, 2, 2});
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        addTableHeader(table, "Description", "Qté", "Prix unitaire", "Total");

        double prixJour = m.getPrix() / 30.0;
        addTableRow(table,
            "Location — " + m.getAdresse() + " (" + m.getVille() + ")",
            loc.getNbJours() + " j",
            String.format("%,.2f MAD/j", prixJour),
            String.format("%,.2f MAD", loc.getMontant())
        );

        if (loc.getPenalite() > 0) {
            addTableRow(table, "Pénalité d'annulation", "1",
                String.format("%,.2f MAD", loc.getPenalite()),
                String.format("%,.2f MAD", loc.getPenalite()));
        }

        doc.add(table);

        // Totaux
        addTotaux(doc, loc.getMontant(), loc.getPenalite(), loc.getMontantPaye(), loc.getMontantRestant());

        addSectionTitle(doc, "INFORMATIONS PAIEMENT");
        addParagraph(doc,
            "Statut : " + loc.getStatutPaiement().toUpperCase() + "\n" +
            "Date émission : " + LocalDate.now().format(FMT) + "\n" +
            "Merci pour votre confiance. HouseRental Pro."
        );

        doc.close();
        return path;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Reçu de paiement
    // ─────────────────────────────────────────────────────────────────────────

    public String genererRecu(Location loc, double montantPaye, String outputPath) throws Exception {
        Maison m = MaisonDAO.getInstance().findById(loc.getIdMaison());
        Utilisateur u = UtilisateurDAO.getInstance().findById(loc.getIdUtilisateur());

        String path = outputPath + "/recu_" + loc.getId() + "_" + System.currentTimeMillis() + ".pdf";
        Document doc = new Document(PageSize.A5, 40, 40, 60, 60);
        PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(path));
        writer.setPageEvent(new HeaderFooterEvent("Reçu de Paiement"));
        doc.open();

        addHeader(doc, "REÇU DE PAIEMENT", "REF-" + System.currentTimeMillis());

        addInfoTable(doc, new String[][]{
            {"Client", u != null ? u.getNomComplet() : "—"},
            {"Bien", m != null ? m.getAdresse() : "—"},
            {"Réservation N°", String.valueOf(loc.getId())},
            {"Montant payé", String.format("%,.2f MAD", montantPaye)},
            {"Date paiement", LocalDate.now().format(FMT)},
            {"Mode paiement", "Virement bancaire / Espèces"},
            {"Restant dû", String.format("%,.2f MAD", loc.getMontantRestant() - montantPaye)},
        });

        Font validFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, PRIMARY);
        Paragraph valid = new Paragraph("✓ PAIEMENT VALIDÉ", validFont);
        valid.setAlignment(Element.ALIGN_CENTER);
        valid.setSpacingBefore(20);
        doc.add(valid);

        doc.close();
        return path;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Helpers internes
    // ─────────────────────────────────────────────────────────────────────────

    private void addHeader(Document doc, String title, String subtitle) throws DocumentException {
        // Logo zone
        PdfPTable header = new PdfPTable(2);
        header.setWidthPercentage(100);
        header.setWidths(new float[]{2, 1});

        Font brandFont = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD, PRIMARY);
        Font subFont   = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.GRAY);

        PdfPCell left = new PdfPCell();
        left.setBorder(Rectangle.NO_BORDER);
        left.addElement(new Phrase("🏠 HouseRental Pro", brandFont));
        left.addElement(new Phrase("Gestion & Location de Maisons", subFont));
        header.addCell(left);

        Font titleFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, DARK);
        Font numFont   = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, PRIMARY);
        PdfPCell right = new PdfPCell();
        right.setBorder(Rectangle.NO_BORDER);
        right.setHorizontalAlignment(Element.ALIGN_RIGHT);
        right.addElement(new Phrase(title + "\n", titleFont));
        right.addElement(new Phrase(subtitle, numFont));
        header.addCell(right);

        doc.add(header);
        addSeparator(doc);
    }

    private void addSectionTitle(Document doc, String title) throws DocumentException {
        Font f = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, WHITE);
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.setSpacingBefore(15);
        PdfPCell c = new PdfPCell(new Phrase("  " + title, f));
        c.setBackgroundColor(DARK);
        c.setPadding(8);
        c.setBorder(Rectangle.NO_BORDER);
        t.addCell(c);
        doc.add(t);
    }

    private void addInfoTable(Document doc, String[][] rows) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2, 3});
        Font keyFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, DARK);
        Font valFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, DARK);
        boolean alt = false;
        for (String[] row : rows) {
            BaseColor bg = alt ? LIGHT_BG : BaseColor.WHITE;
            PdfPCell k = new PdfPCell(new Phrase(row[0], keyFont));
            PdfPCell v = new PdfPCell(new Phrase(row[1] != null ? row[1] : "—", valFont));
            for (PdfPCell c : new PdfPCell[]{k, v}) {
                c.setBackgroundColor(bg);
                c.setPadding(7);
                c.setBorderColor(BORDER);
                c.setBorderWidth(0.5f);
            }
            table.addCell(k); table.addCell(v);
            alt = !alt;
        }
        doc.add(table);
    }

    private void addTableHeader(PdfPTable table, String... headers) {
        Font f = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);
        for (String h : headers) {
            PdfPCell c = new PdfPCell(new Phrase(h, f));
            c.setBackgroundColor(PRIMARY);
            c.setPadding(8);
            c.setBorder(Rectangle.NO_BORDER);
            table.addCell(c);
        }
    }

    private void addTableRow(PdfPTable table, String... vals) {
        Font f = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, DARK);
        for (String v : vals) {
            PdfPCell c = new PdfPCell(new Phrase(v, f));
            c.setPadding(7);
            c.setBorderColor(BORDER);
            c.setBorderWidth(0.5f);
            table.addCell(c);
        }
    }

    private void addTotaux(Document doc, double montant, double penalite,
                           double paye, double restant) throws DocumentException {
        PdfPTable t = new PdfPTable(2);
        t.setWidthPercentage(50);
        t.setHorizontalAlignment(Element.ALIGN_RIGHT);
        t.setSpacingBefore(10);
        Font kf = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, DARK);
        Font vf = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, DARK);
        Font tf = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, PRIMARY);

        addTotalRow(t, "Sous-total", String.format("%,.2f MAD", montant), kf, vf, BaseColor.WHITE);
        if (penalite > 0)
            addTotalRow(t, "Pénalité", String.format("%,.2f MAD", penalite), kf, vf, LIGHT_BG);
        addTotalRow(t, "Montant payé", String.format("- %,.2f MAD", paye), kf, vf, LIGHT_BG);
        addTotalRow(t, "RESTANT DÛ", String.format("%,.2f MAD", restant), tf, tf, new BaseColor(0xFF, 0xF3, 0xCD));
        doc.add(t);
    }

    private void addTotalRow(PdfPTable t, String label, String val, Font kf, Font vf, BaseColor bg) {
        PdfPCell k = new PdfPCell(new Phrase(label, kf));
        PdfPCell v = new PdfPCell(new Phrase(val, vf));
        for (PdfPCell c : new PdfPCell[]{k, v}) {
            c.setBackgroundColor(bg); c.setPadding(7);
            c.setBorderColor(BORDER); c.setBorderWidth(0.5f);
        }
        v.setHorizontalAlignment(Element.ALIGN_RIGHT);
        t.addCell(k); t.addCell(v);
    }

    private void addParagraph(Document doc, String text) throws DocumentException {
        Font f = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, DARK);
        Paragraph p = new Paragraph(text, f);
        p.setSpacingBefore(8);
        p.setLeading(16);
        doc.add(p);
    }

    private void addSignatureSection(Document doc) throws DocumentException {
        PdfPTable t = new PdfPTable(2);
        t.setWidthPercentage(100);
        t.setSpacingBefore(30);
        Font f = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, DARK);
        PdfPCell b = new PdfPCell(new Phrase(
            "Signature du Bailleur :\n\n\n\n________________________\n" +
            "Date : ____ / ____ / ________", f));
        PdfPCell l = new PdfPCell(new Phrase(
            "Signature du Locataire :\n\n\n\n________________________\n" +
            "Date : ____ / ____ / ________", f));
        for (PdfPCell c : new PdfPCell[]{b, l}) {
            c.setBorder(Rectangle.NO_BORDER); c.setPadding(10);
        }
        t.addCell(b); t.addCell(l);
        doc.add(t);
    }

    private void addSeparator(Document doc) throws DocumentException {
        // LineSeparator(lineWidth, percentage, color, align, offset)
        LineSeparator sep = new LineSeparator(1.0f, 100.0f, PRIMARY, Element.ALIGN_CENTER, -5.0f);
        Chunk chunk = new Chunk(sep);
        doc.add(chunk);
        doc.add(Chunk.NEWLINE);
    }

    private static final BaseColor WHITE = BaseColor.WHITE;

    // ─────────────────────────────────────────────────────────────────────────
    //  En-tête / Pied de page automatiques
    // ─────────────────────────────────────────────────────────────────────────

    private static class HeaderFooterEvent extends PdfPageEventHelper {
        private final String docTitle;
        HeaderFooterEvent(String title) { this.docTitle = title; }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            Font f = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, BaseColor.GRAY);
            // Pied de page
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                new Phrase("HouseRental Pro | " + docTitle + " | Page " + writer.getPageNumber(), f),
                document.getPageSize().getWidth() / 2, 30, 0);
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                new Phrase("© 2025 HouseRental Pro — Confidentiel", f),
                document.leftMargin(), 30, 0);
        }
    }
}
