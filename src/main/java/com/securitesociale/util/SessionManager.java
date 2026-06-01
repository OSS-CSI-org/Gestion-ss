package com.securitesociale.util;

import com.securitesociale.model.Medecin;

import java.time.LocalDateTime;

/**
 * Gestionnaire de session utilisateur (singleton de session).
 * Stocke l'utilisateur connecté et son rôle pour toute la durée de la session.
 */
public class SessionManager {

    public enum Role { AGENT_SS, MEDECIN }

    private static SessionManager instance;

    private String loginUtilisateur;
    private Role role;
    private Integer idMedecin;         // non null si role == MEDECIN
    private String nomCompletMedecin;  // non null si role == MEDECIN
    private String typeMedecin;        // 'GENERALISTE' ou 'SPECIALISTE'
    private LocalDateTime loginTime;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    // ── Initialisation de session ─────────────────────────────────

    public void ouvrirSessionAgentSS(String login) {
        this.loginUtilisateur = login;
        this.role = Role.AGENT_SS;
        this.idMedecin = null;
        this.nomCompletMedecin = null;
        this.typeMedecin = null;
        this.loginTime = LocalDateTime.now();
    }

    public void ouvrirSessionMedecin(Medecin medecin) {
        this.loginUtilisateur = medecin.getLogin();
        this.role = Role.MEDECIN;
        this.idMedecin = medecin.getNumMedecin();
        this.nomCompletMedecin = "Dr. " + medecin.getPrenom() + " " + medecin.getNom();
        this.typeMedecin = medecin.getTypeMedecin();
        this.loginTime = LocalDateTime.now();
    }

    public void fermerSession() {
        this.loginUtilisateur = null;
        this.role = null;
        this.idMedecin = null;
        this.nomCompletMedecin = null;
        this.typeMedecin = null;
        this.loginTime = null;
    }

    // ── Accesseurs ────────────────────────────────────────────────

    public boolean estConnecte() { return loginUtilisateur != null; }

    public boolean estAgentSS() { return Role.AGENT_SS.equals(role); }

    public boolean estMedecin() { return Role.MEDECIN.equals(role); }

    public boolean estGeneraliste() {
        return estMedecin() && "GENERALISTE".equalsIgnoreCase(typeMedecin);
    }

    public boolean estSpecialiste() {
        return estMedecin() && "SPECIALISTE".equalsIgnoreCase(typeMedecin);
    }

    public String getLoginUtilisateur() { return loginUtilisateur; }

    public Role getRole() { return role; }

    public Integer getIdMedecin() { return idMedecin; }

    public String getNomCompletMedecin() { return nomCompletMedecin; }

    public String getTypeMedecin() { return typeMedecin; }

    public LocalDateTime getLoginTime() { return loginTime; }
}
