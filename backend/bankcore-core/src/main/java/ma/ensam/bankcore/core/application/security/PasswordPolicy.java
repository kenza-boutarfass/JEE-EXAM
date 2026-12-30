package ma.ensam.bankcore.core.application.security;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Politique de mot de passe et verrouillage anti-brute-force (S-05) :
 * - longueur >= 12 caractères avec majuscule, minuscule, chiffre et caractère spécial ;
 * - verrouillage du compte après 5 tentatives échouées.
 */
public final class PasswordPolicy {
    public static final int MIN_LENGTH = 12;
    public static final int MAX_FAILED_ATTEMPTS = 5;

    private final Map<String, Integer> failedAttempts = new ConcurrentHashMap<>();

    public static void validatePasswordStrength(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            throw new IllegalArgumentException("Password must be at least " + MIN_LENGTH + " characters long");
        }
        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(c -> !Character.isLetterOrDigit(c));
        if (!hasUpper || !hasLower || !hasDigit || !hasSpecial) {
            throw new IllegalArgumentException(
                    "Password must contain uppercase, lowercase, digit and special character"
            );
        }
    }

    public boolean isLocked(String username) {
        return failedAttempts.getOrDefault(normalize(username), 0) >= MAX_FAILED_ATTEMPTS;
    }

    public int recordFailure(String username) {
        return failedAttempts.merge(normalize(username), 1, Integer::sum);
    }

    public void resetFailures(String username) {
        failedAttempts.remove(normalize(username));
    }

    private static String normalize(String username) {
        return username == null ? "" : username.trim().toLowerCase();
    }
}
