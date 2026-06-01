package com.securitesociale.service;

import com.securitesociale.dao.LogDAO;
import com.securitesociale.util.SessionManager;

/**
 * Service de journalisation des actions (traçabilité).
 * À appeler depuis tous les contrôleurs pour toute action critique.
 */
public class LogService {

    // Codes d'action standardisés
    public static final String LOGIN_SUCCESS       = "LOGIN_SUCCESS";
    public static final String LOGIN_FAILED        = "LOGIN_FAILED";
    public static final String LOGOUT              = "LOGOUT";
    public static final String CREATE_ASSURE       = "CREATE_ASSURE";
    public static final String UPDATE_ASSURE       = "UPDATE_ASSURE";
    public static final String DELETE_ASSURE       = "DELETE_ASSURE";
    public static final String CREATE_MEDECIN      = "CREATE_MEDECIN";
    public static final String UPDATE_MEDECIN      = "UPDATE_MEDECIN";
    public static final String DISABLE_MEDECIN     = "DISABLE_MEDECIN";
    public static final String CREATE_CONSULTATION = "CREATE_CONSULTATION";
    public static final String CREATE_FEUILLE      = "CREATE_FEUILLE";
    public static final String VALIDATE_FEUILLE    = "VALIDATE_FEUILLE";
    public static final String REJECT_FEUILLE      = "REJECT_FEUILLE";
    public static final String CREATE_PRESCRIPTION = "CREATE_PRESCRIPTION";
    public static final String CREATE_REMBOURSEMENT= "CREATE_REMBOURSEMENT";
    public static final String CHANGE_PASSWORD     = "CHANGE_PASSWORD";
    public static final String GENERATE_PDF        = "GENERATE_PDF";

    private static final LogDAO logDAO = new LogDAO();

    private LogService() {}

    /**
     * Enregistre une action dans le journal d'audit.
     */
    public static void log(String action, String details) {
        String utilisateur = SessionManager.getInstance().estConnecte()
                ? SessionManager.getInstance().getLoginUtilisateur()
                : "ANONYMOUS";
        logDAO.enregistrer(utilisateur, action, details);
    }

    public static void log(String utilisateur, String action, String details) {
        logDAO.enregistrer(utilisateur, action, details);
    }
}
