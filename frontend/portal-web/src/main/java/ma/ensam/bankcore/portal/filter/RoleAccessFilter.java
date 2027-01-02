package ma.ensam.bankcore.portal.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

/**
 * Filter 3/3 : contrôle d'accès RBAC côté serveur (S-06, S-07) sur les routes du portail.
 * Renvoie 401 si non authentifié et 403 si le rôle est insuffisant.
 */
@WebFilter("/*")
public class RoleAccessFilter implements Filter {
    public static final String SESSION_USER = "AUTH_USER";
    public static final String SESSION_ROLE = "AUTH_ROLE";

    private static final Set<String> PUBLIC_PATHS = Set.of("/", "/dashboard", "/login", "/lang", "/health");
    private static final Set<String> ADMIN_ROLES = Set.of("ADMIN", "DIRECTEUR_AGENCE");
    private static final Set<String> AUDIT_ROLES = Set.of("ADMIN", "ANALYSTE_RISQUE", "DIRECTEUR_AGENCE");
    private static final Set<String> CREDIT_ROLES = Set.of("CLIENT", "CONSEILLER", "DIRECTEUR_AGENCE", "ANALYSTE_RISQUE", "ADMIN");
    private static final Set<String> TRANSFER_ROLES = Set.of("CLIENT", "CONSEILLER", "CAISSIER", "DIRECTEUR_AGENCE", "ADMIN");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!(request instanceof HttpServletRequest httpReq) || !(response instanceof HttpServletResponse httpRes)) {
            chain.doFilter(request, response);
            return;
        }

        String path = normalizePath(httpReq);
        if (PUBLIC_PATHS.contains(path) || path.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpReq.getSession(false);
        String user = session == null ? null : (String) session.getAttribute(SESSION_USER);
        String role = session == null ? null : (String) session.getAttribute(SESSION_ROLE);

        if (user == null || user.isBlank() || role == null || role.isBlank()) {
            httpRes.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication required");
            return;
        }

        if (path.startsWith("/admin") && !ADMIN_ROLES.contains(role)) {
            httpRes.sendError(HttpServletResponse.SC_FORBIDDEN, "Insufficient role for administration");
            return;
        }
        if (path.startsWith("/audit") && !AUDIT_ROLES.contains(role)) {
            httpRes.sendError(HttpServletResponse.SC_FORBIDDEN, "Insufficient role for audit");
            return;
        }
        if (path.startsWith("/credits") && !CREDIT_ROLES.contains(role)) {
            httpRes.sendError(HttpServletResponse.SC_FORBIDDEN, "Insufficient role for credit operations");
            return;
        }
        if (path.startsWith("/transfers") && !TRANSFER_ROLES.contains(role)) {
            httpRes.sendError(HttpServletResponse.SC_FORBIDDEN, "Insufficient role for transfer operations");
            return;
        }

        chain.doFilter(request, response);
    }

    private static String normalizePath(HttpServletRequest req) {
        String uri = req.getRequestURI();
        if (uri != null) {
            int semi = uri.indexOf(';');
            if (semi >= 0) {
                uri = uri.substring(0, semi);
            }
        }
        String ctx = req.getContextPath();
        if (ctx != null && !ctx.isEmpty() && uri != null && uri.startsWith(ctx)) {
            uri = uri.substring(ctx.length());
        }
        return uri == null || uri.isEmpty() ? "/" : uri;
    }
}
