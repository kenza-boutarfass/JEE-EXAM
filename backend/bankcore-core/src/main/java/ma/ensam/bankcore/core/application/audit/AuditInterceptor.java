package ma.ensam.bankcore.core.application.audit;

import jakarta.annotation.Priority;
import jakarta.ejb.EJB;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import ma.ensam.bankcore.core.application.AuditServiceBean;

/**
 * Intercepteur EJB/CDI {@code @AroundInvoke} traçant automatiquement
 * les lectures et modifications de comptes et d'opérations (RM-08).
 */
@Audited
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class AuditInterceptor {
    @EJB
    private AuditServiceBean auditService;

    @AroundInvoke
    public Object auditCall(InvocationContext context) throws Exception {
        Audited annotation = context.getMethod().getAnnotation(Audited.class);
        if (annotation == null) {
            annotation = context.getTarget().getClass().getAnnotation(Audited.class);
        }
        String action = annotation != null && !annotation.action().isBlank()
                ? annotation.action()
                : context.getMethod().getName().toUpperCase();
        String entityType = annotation != null && !annotation.entityType().isBlank()
                ? annotation.entityType()
                : "ACCOUNT_OR_OPERATION";
        String entityId = context.getParameters().length > 0 && context.getParameters()[0] != null
                ? String.valueOf(context.getParameters()[0])
                : "N/A";

        AuditContext.CallerInfo caller = AuditContext.current();
        try {
            Object result = context.proceed();
            if (auditService != null) {
                auditService.record(
                        caller.actor(),
                        caller.role(),
                        action,
                        entityType,
                        entityId,
                        caller.ipAddress(),
                        "SUCCESS"
                );
            }
            return result;
        } catch (Exception ex) {
            if (auditService != null) {
                auditService.record(
                        caller.actor(),
                        caller.role(),
                        action + "_FAILED",
                        entityType,
                        entityId,
                        caller.ipAddress(),
                        ex.getClass().getSimpleName() + ": " + ex.getMessage()
                );
            }
            throw ex;
        }
    }
}
