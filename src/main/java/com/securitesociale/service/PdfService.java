package com.securitesociale.service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.securitesociale.model.FeuilleMaladie;
import com.securitesociale.model.Remboursement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Service de génération de factures PDF avec iText 7.
 * Conforme au Plan de développement OSS — Tâche critique §3.2.
 */
public class PdfService {

    private static final Logger log = LoggerFactory.getLogger(PdfService.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    // Bleu pétrole institutionnel OSS
    private static final DeviceRgb COULEUR_OSS = new DeviceRgb(0x1A, 0x5C, 0x72);
    private static final DeviceRgb COULEUR_TEAL = new DeviceRgb(0x00, 0x9B, 0x8D);

    /**
     * Génère une facture PDF de remboursement dans le répertoire courant.
     * Fichier nommé : facture_remboursement_NFEUILLE_DATE.pdf
     */
    public String genererFactureRemboursement(Remboursement remb, FeuilleMaladie feuille) {
        String nomFichier = String.format("facture_remboursement_%d_%s.pdf",
                remb.getNumFeuille(),
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));

        // Répertoire de sortie — dossier "factures" dans le répertoire courant
        File dir = new File("factures");
        if (!dir.exists()) dir.mkdirs();
        String chemin = dir.getAbsolutePath() + File.separator + nomFichier;

        try (PdfWriter writer = new PdfWriter(chemin);
             PdfDocument pdf = new PdfDocument(writer);
             Document doc = new Document(pdf, PageSize.A4)) {

            doc.setMargins(40, 50, 40, 50);

            // ── En-tête ──────────────────────────────────────────────
            Paragraph entete = new Paragraph("ORGANISME DE SÉCURITÉ SOCIALE")
                    .setFontSize(20)
                    .setBold()
                    .setFontColor(COULEUR_OSS)
                    .setTextAlignment(TextAlignment.CENTER);
            doc.add(entete);

            doc.add(new Paragraph("AVIS DE REMBOURSEMENT")
                    .setFontSize(14)
                    .setFontColor(COULEUR_TEAL)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(5));

            doc.add(new Paragraph("─────────────────────────────────────────────────────────────")
                    .setFontColor(COULEUR_OSS)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(10));

            // ── Informations générales ───────────────────────────────
            doc.add(new Paragraph(String.format("Date d'émission : %s",
                    LocalDate.now().format(DATE_FORMAT)))
                    .setFontSize(10).setTextAlignment(TextAlignment.RIGHT));

            doc.add(new Paragraph(String.format("N° Remboursement : %d",
                    remb.getNumRemboursement()))
                    .setFontSize(10).setTextAlignment(TextAlignment.RIGHT).setMarginBottom(15));

            // ── Bénéficiaire ─────────────────────────────────────────
            doc.add(new Paragraph("BÉNÉFICIAIRE")
                    .setFontSize(12).setBold().setFontColor(COULEUR_OSS).setMarginBottom(5));

            Table tableAssure = new Table(UnitValue.createPercentArray(new float[]{40, 60}))
                    .setWidth(UnitValue.createPercentValue(100));
            addTableRow(tableAssure, "Assuré :", feuille.getNomAssure());
            addTableRow(tableAssure, "Médecin traitant :", feuille.getNomMedecin());
            addTableRow(tableAssure, "Date de consultation :",
                    feuille.getDateConsult() != null ? feuille.getDateConsult().format(DATE_FORMAT) : "—");
            addTableRow(tableAssure, "N° Feuille de maladie :", String.valueOf(remb.getNumFeuille()));
            doc.add(tableAssure);

            doc.add(new Paragraph(" ").setMarginTop(10));

            // ── Détail du remboursement ──────────────────────────────
            doc.add(new Paragraph("DÉTAIL DU REMBOURSEMENT")
                    .setFontSize(12).setBold().setFontColor(COULEUR_OSS).setMarginBottom(5));

            Table tableRemb = new Table(UnitValue.createPercentArray(new float[]{40, 60}))
                    .setWidth(UnitValue.createPercentValue(100));
            addTableRow(tableRemb, "Nature :", remb.getNature());
            addTableRow(tableRemb, "Taux de remboursement :",
                    remb.getTaux() != null ? remb.getTaux().toPlainString() + " %" : "—");
            addTableRowHighlight(tableRemb, "MONTANT REMBOURSÉ :",
                    remb.getMontant() != null ? remb.getMontant().toPlainString() + " FCFA" : "—");
            addTableRow(tableRemb, "Mode de règlement :", remb.getModeReglement());
            addTableRow(tableRemb, "Statut :", "EFFECTUÉ");
            doc.add(tableRemb);

            doc.add(new Paragraph(" ").setMarginTop(15));

            // ── Pied de page ─────────────────────────────────────────
            doc.add(new Paragraph("─────────────────────────────────────────────────────────────")
                    .setFontColor(COULEUR_OSS).setTextAlignment(TextAlignment.CENTER));

            doc.add(new Paragraph(
                    "Ce document constitue un justificatif officiel de remboursement.\n" +
                    "Pour toute réclamation, contacter votre agence OSS.")
                    .setFontSize(9)
                    .setFontColor(ColorConstants.GRAY)
                    .setTextAlignment(TextAlignment.CENTER));

            log.info("Facture PDF générée : {}", chemin);
            return chemin;

        } catch (Exception e) {
            log.error("Erreur génération PDF : {}", e.getMessage());
            throw new RuntimeException("Impossible de générer la facture PDF", e);
        }
    }

    private void addTableRow(Table table, String label, String valeur) {
        table.addCell(new Cell().add(new Paragraph(label).setBold().setFontSize(10))
                .setBorder(null).setBackgroundColor(new DeviceRgb(0xF0, 0xF8, 0xFF)));
        table.addCell(new Cell().add(new Paragraph(valeur != null ? valeur : "—").setFontSize(10))
                .setBorder(null));
    }

    private void addTableRowHighlight(Table table, String label, String valeur) {
        table.addCell(new Cell().add(new Paragraph(label).setBold().setFontSize(11)
                        .setFontColor(COULEUR_OSS))
                .setBorder(null).setBackgroundColor(new DeviceRgb(0xE0, 0xF0, 0xF8)));
        table.addCell(new Cell().add(new Paragraph(valeur != null ? valeur : "—")
                        .setFontSize(11).setBold().setFontColor(COULEUR_TEAL))
                .setBorder(null).setBackgroundColor(new DeviceRgb(0xE0, 0xF0, 0xF8)));
    }
}
