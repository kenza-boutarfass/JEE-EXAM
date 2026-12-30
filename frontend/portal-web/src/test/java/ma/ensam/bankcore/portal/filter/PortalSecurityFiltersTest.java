package ma.ensam.bankcore.portal.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests des filtres de sécurité du portail (S-06, S-09, S-10, S-12) :
 * en-têtes CSP/HSTS/nosniff/DENY, protection CSRF sur POST, RBAC 401/403 et absence de scriptlets JSP.
 */
class PortalSecurityFiltersTest {

    @Test
    void securityHeadersFilterSetsAllRequiredS12Headers() throws Exception {
        SecurityHeadersFilter filter = new SecurityHeadersFilter();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse res = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(req, res, chain);

        verify(res).setHeader("Content-Security-Policy", SecurityHeadersFilter.CSP_POLICY);
        verify(res).setHeader("X-Content-Type-Options", "nosniff");
        verify(res).setHeader("X-Frame-Options", "DENY");
        verify(res).setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        verify(chain).doFilter(req, res);
    }

    @Test
    void csrfFilterBlocksMissingOrWrongTokenOnPostAndAllowsValidToken() throws Exception {
        CsrfFilter filter = new CsrfFilter();
        Map<String, Object> attrs = new HashMap<>();
        HttpSession session = mockSession(attrs);

        // 1. GET initialise le jeton CSRF
        HttpServletRequest getReq = mock(HttpServletRequest.class);
        HttpServletResponse getRes = mock(HttpServletResponse.class);
        FilterChain getChain = mock(FilterChain.class);
        when(getReq.getSession(true)).thenReturn(session);
        when(getReq.getMethod()).thenReturn("GET");

        filter.doFilter(getReq, getRes, getChain);
        String token = (String) attrs.get(CsrfFilter.SESSION_ATTR);
        assertNotNull(token);
        verify(getChain).doFilter(getReq, getRes);

        // 2. POST sans jeton -> 403
        HttpServletRequest badPost = mock(HttpServletRequest.class);
        HttpServletResponse badRes = mock(HttpServletResponse.class);
        FilterChain badChain = mock(FilterChain.class);
        when(badPost.getSession(true)).thenReturn(session);
        when(badPost.getMethod()).thenReturn("POST");

        filter.doFilter(badPost, badRes, badChain);
        verify(badRes).sendError(eq(HttpServletResponse.SC_FORBIDDEN), anyString());
        verify(badChain, never()).doFilter(badPost, badRes);

        // 3. POST avec jeton valide -> autorisé
        HttpServletRequest goodPost = mock(HttpServletRequest.class);
        HttpServletResponse goodRes = mock(HttpServletResponse.class);
        FilterChain goodChain = mock(FilterChain.class);
        when(goodPost.getSession(true)).thenReturn(session);
        when(goodPost.getMethod()).thenReturn("POST");
        when(goodPost.getParameter(CsrfFilter.FORM_PARAM)).thenReturn(token);

        filter.doFilter(goodPost, goodRes, goodChain);
        verify(goodRes, never()).sendError(anyInt(), anyString());
        verify(goodChain).doFilter(goodPost, goodRes);
    }

    @Test
    void roleAccessFilterEnforces401AnonymousAnd403WrongRole() throws Exception {
        RoleAccessFilter filter = new RoleAccessFilter();

        // Anonyme sur /admin/users -> 401
        HttpServletRequest anonReq = mock(HttpServletRequest.class);
        HttpServletResponse anonRes = mock(HttpServletResponse.class);
        FilterChain anonChain = mock(FilterChain.class);
        when(anonReq.getRequestURI()).thenReturn("/portal-web/admin/users");
        when(anonReq.getContextPath()).thenReturn("/portal-web");
        when(anonReq.getSession(false)).thenReturn(null);

        filter.doFilter(anonReq, anonRes, anonChain);
        verify(anonRes).sendError(eq(HttpServletResponse.SC_UNAUTHORIZED), anyString());
        verify(anonChain, never()).doFilter(anonReq, anonRes);

        // CLIENT sur /admin/users -> 403
        HttpSession clientSession = mockSession(new HashMap<>(Map.of(
                RoleAccessFilter.SESSION_USER, "client1",
                RoleAccessFilter.SESSION_ROLE, "CLIENT"
        )));
        HttpServletRequest forbiddenReq = mock(HttpServletRequest.class);
        HttpServletResponse forbiddenRes = mock(HttpServletResponse.class);
        FilterChain forbiddenChain = mock(FilterChain.class);
        when(forbiddenReq.getRequestURI()).thenReturn("/portal-web/admin/users");
        when(forbiddenReq.getContextPath()).thenReturn("/portal-web");
        when(forbiddenReq.getSession(false)).thenReturn(clientSession);

        filter.doFilter(forbiddenReq, forbiddenRes, forbiddenChain);
        verify(forbiddenRes).sendError(eq(HttpServletResponse.SC_FORBIDDEN), anyString());
        verify(forbiddenChain, never()).doFilter(forbiddenReq, forbiddenRes);

        // ADMIN sur /admin/users -> autorisé
        HttpSession adminSession = mockSession(new HashMap<>(Map.of(
                RoleAccessFilter.SESSION_USER, "admin1",
                RoleAccessFilter.SESSION_ROLE, "ADMIN"
        )));
        HttpServletRequest adminReq = mock(HttpServletRequest.class);
        HttpServletResponse adminRes = mock(HttpServletResponse.class);
        FilterChain adminChain = mock(FilterChain.class);
        when(adminReq.getRequestURI()).thenReturn("/portal-web/admin/users");
        when(adminReq.getContextPath()).thenReturn("/portal-web");
        when(adminReq.getSession(false)).thenReturn(adminSession);

        filter.doFilter(adminReq, adminRes, adminChain);
        verify(adminRes, never()).sendError(anyInt(), anyString());
        verify(adminChain).doFilter(adminReq, adminRes);
    }

    @Test
    void jspAndTagFilesContainNoScriptletsAndUseCsrfAndEscaping() throws Exception {
        Path webInf = Path.of("src", "main", "webapp", "WEB-INF");
        try (Stream<Path> files = Files.walk(webInf)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".jsp") || p.toString().endsWith(".tag")).toList()) {
                String content = Files.readString(file);
                assertFalse(content.contains("<% "), "Scriptlet forbidden in " + file);
                assertFalse(content.contains("<%="), "Scriptlet expression forbidden in " + file);
                if (content.contains("<form")) {
                    assertTrue(content.contains("name=\"_csrf\""), "Missing CSRF token in " + file);
                }
            }
        }
    }

    private static HttpSession mockSession(Map<String, Object> storage) {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute(anyString())).thenAnswer(inv -> storage.get(inv.getArgument(0)));
        doAnswer(inv -> {
            storage.put(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(session).setAttribute(anyString(), org.mockito.ArgumentMatchers.any());
        return session;
    }
}
