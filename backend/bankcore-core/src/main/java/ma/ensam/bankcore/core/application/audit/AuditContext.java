package ma.ensam.bankcore.core.application.audit;

import ma.ensam.bankcore.core.domain.entity.BankRole;

/**
 * Contexte de requête courant utilisé par l'intercepteur d'audit {@link AuditInterceptor}
 * pour capturer qui agit, son rôle et son adresse IP.
 */
public final class AuditContext {
    private static final ThreadLocal<CallerInfo> CURRENT = new ThreadLocal<>();

    private AuditContext() {
    }

    public static void set(String actor, BankRole role, String ipAddress) {
        CURRENT.set(new CallerInfo(
                actor == null || actor.isBlank() ? "SYSTEM" : actor.trim(),
                role == null ? "SYSTEM" : role.name(),
                ipAddress == null || ipAddress.isBlank() ? "127.0.0.1" : ipAddress.trim()
        ));
    }

    public static CallerInfo current() {
        CallerInfo info = CURRENT.get();
        return info != null ? info : new CallerInfo("SYSTEM", "SYSTEM", "127.0.0.1");
    }

    public static void clear() {
        CURRENT.remove();
    }

    public record CallerInfo(String actor, String role, String ipAddress) {
    }
}
