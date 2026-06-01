package com.securitesociale.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Utilitaire de gestion des mots de passe avec BCrypt.
 * Aucun mot de passe ne doit jamais être stocké en clair.
 */
public class PasswordUtil {

    private static final int BCRYPT_COST = 12;

    private PasswordUtil() {}

    /**
     * Hache un mot de passe avec BCrypt (coût 12).
     * @param plainPassword mot de passe en clair
     * @return hash BCrypt
     */
    public static String hash(String plainPassword) {
        return BCrypt.withDefaults().hashToString(BCRYPT_COST, plainPassword.toCharArray());
    }

    /**
     * Vérifie un mot de passe contre un hash BCrypt.
     * @param plainPassword mot de passe en clair
     * @param hash          hash BCrypt stocké en base
     * @return true si le mot de passe correspond au hash
     */
    public static boolean verify(String plainPassword, String hash) {
        BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), hash);
        return result.verified;
    }

    /**
     * Génère le mot de passe par défaut pour les nouveaux médecins.
     * Format: Medecin@YYYY (année courante)
     */
    public static String genererMotDePasseDefaut() {
        int annee = java.time.Year.now().getValue();
        return "Medecin@" + annee;
    }

    /**
     * Valide la complexité d'un mot de passe.
     * Règles : min 8 chars, 1 majuscule, 1 chiffre, 1 caractère spécial.
     */
    public static boolean validerComplexite(String password) {
        if (password == null || password.length() < 8) return false;
        boolean hasMaj = password.chars().anyMatch(Character::isUpperCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(c -> "!@#$%^&*()_+-=[]{}|;':\",./<>?".indexOf(c) >= 0);
        return hasMaj && hasDigit && hasSpecial;
    }

    /**
     * Évalue la force d'un mot de passe.
     * @return 0=vide, 1=faible, 2=moyen, 3=fort
     */
    public static int evaluerForce(String password) {
        if (password == null || password.isEmpty()) return 0;
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;
        if (password.chars().anyMatch(Character::isUpperCase) &&
            password.chars().anyMatch(Character::isLowerCase)) score++;
        if (password.chars().anyMatch(Character::isDigit)) score++;
        if (password.chars().anyMatch(c -> "!@#$%^&*()_+-=[]{}|;':\",./<>?".indexOf(c) >= 0)) score++;
        if (score <= 1) return 1;
        if (score <= 3) return 2;
        return 3;
    }
}
