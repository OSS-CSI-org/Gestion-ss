package com.securitesociale.service;

import com.securitesociale.dao.FeuilleMaladieDAO;
import com.securitesociale.dao.LogDAO;
import com.securitesociale.dao.RemboursementDAO;
import com.securitesociale.model.FeuilleMaladie;
import com.securitesociale.model.Remboursement;
import com.securitesociale.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Service de gestion des remboursements.
 *
 * RÈGLES MÉTIER (Plan de développement OSS — §3.2) :
 *   - Consultation généraliste : 10 000 FCFA × 100% = 10 000 FCFA
 *   - Consultation spécialiste  : 12 000 FCFA × 80%  =  9 600 FCFA
 */
public class RemboursementService {

    private static final Logger log = LoggerFactory.getLogger(RemboursementService.class);

    // Tarifs de référence (FCFA)
    public static final BigDecimal TARIF_GENERALISTE  = new BigDecimal("10000.00");
    public static final BigDecimal TARIF_SPECIALISTE  = new BigDecimal("12000.00");
    public static final BigDecimal TAUX_GENERALISTE   = new BigDecimal("100.00");
    public static final BigDecimal TAUX_SPECIALISTE   = new BigDecimal("80.00");

    private final RemboursementDAO remboursementDAO = new RemboursementDAO();
    private final FeuilleMaladieDAO feuilleDAO = new FeuilleMaladieDAO();
    private final LogDAO logDAO = new LogDAO();
    private final PdfService pdfService = new PdfService();

    /**
     * Traite un remboursement pour une feuille de maladie.
     * Calcule automatiquement le montant selon le type de médecin.
     *
     * @param numFeuille    numéro de la feuille de maladie
     * @param typeMedecin   'GENERALISTE' ou 'SPECIALISTE'
     * @param modeReglement 'VIREMENT' ou 'CASH'
     * @return true si le remboursement est créé avec succès
     */
    public boolean traiterRemboursement(int numFeuille, String typeMedecin, String modeReglement) {
        Optional<FeuilleMaladie> feuilleOpt = feuilleDAO.trouverParId(numFeuille);
        if (feuilleOpt.isEmpty()) {
            log.warn("Feuille #{} introuvable.", numFeuille);
            return false;
        }

        FeuilleMaladie feuille = feuilleOpt.get();
        if (!"EN_ATTENTE".equalsIgnoreCase(feuille.getStatut())) {
            log.warn("Feuille #{} déjà traitée (statut: {}).", numFeuille, feuille.getStatut());
            return false;
        }

        // Calcul automatique selon le type de médecin
        BigDecimal montant = calculerMontant(typeMedecin);
        BigDecimal taux = "SPECIALISTE".equalsIgnoreCase(typeMedecin) ? TAUX_SPECIALISTE : TAUX_GENERALISTE;
        String nature = "SPECIALISTE".equalsIgnoreCase(typeMedecin)
                ? "Consultation spécialiste" : "Consultation généraliste";

        Remboursement remb = new Remboursement();
        remb.setNature(nature);
        remb.setTaux(taux);
        remb.setMontant(montant);
        remb.setModeReglement(modeReglement);
        remb.setStatut("EFFECTUE");
        remb.setNumFeuille(numFeuille);

        boolean ok = remboursementDAO.creer(remb);
        if (ok) {
            // Valider la feuille
            feuilleDAO.changerStatut(numFeuille, "VALIDEE");

            String utilisateur = SessionManager.getInstance().getLoginUtilisateur();
            logDAO.enregistrer(utilisateur, "CREATE_REMBOURSEMENT",
                    String.format("Remboursement feuille #%d — %s — %.2f FCFA — %s",
                            numFeuille, nature, montant, modeReglement));

            // Générer la facture PDF
            try {
                pdfService.genererFactureRemboursement(remb, feuille);
            } catch (Exception e) {
                log.warn("Génération PDF non critique — {}", e.getMessage());
            }

            log.info("Remboursement traité : feuille #{} — {} FCFA", numFeuille, montant);
        }
        return ok;
    }

    /**
     * Calcule le montant du remboursement.
     */
    public BigDecimal calculerMontant(String typeMedecin) {
        if ("SPECIALISTE".equalsIgnoreCase(typeMedecin)) {
            // 12 000 FCFA × 80% = 9 600 FCFA
            return TARIF_SPECIALISTE.multiply(TAUX_SPECIALISTE).divide(BigDecimal.valueOf(100));
        }
        // 10 000 FCFA × 100% = 10 000 FCFA
        return TARIF_GENERALISTE;
    }

    /**
     * Calcule le montant affiché dans un récapitulatif avant validation.
     */
    public String getRecapitulatif(String typeMedecin, String modeReglement) {
        BigDecimal montant = calculerMontant(typeMedecin);
        BigDecimal taux = "SPECIALISTE".equalsIgnoreCase(typeMedecin) ? TAUX_SPECIALISTE : TAUX_GENERALISTE;
        String tarif = "SPECIALISTE".equalsIgnoreCase(typeMedecin)
                ? "12 000 FCFA (spécialiste)" : "10 000 FCFA (généraliste)";

        return String.format(
                "Type consultation : %s%n" +
                "Tarif de référence : %s%n" +
                "Taux de remboursement : %.0f%%%n" +
                "Montant remboursé : %.2f FCFA%n" +
                "Mode de règlement : %s",
                typeMedecin, tarif, taux, montant, modeReglement);
    }
}
