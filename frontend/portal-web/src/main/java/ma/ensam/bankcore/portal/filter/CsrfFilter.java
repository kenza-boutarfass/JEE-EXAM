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
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

/**
 * Filter 2/3 : protection CSRF (S-09) sur tous les formulaires et requêtes mutantes JSP/Servlet.
 */
@WebFilter("/*")
public class CsrfFilter implements Filter {
    public static final String SESSION_ATTR = "CSRF_TOKEN";
    public static final String FORM_PARAM = "_csrf";
    public static final String HEADER_NAME = "X-CSRF-Token";

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!(request instanceof HttpServletRequest httpReq) || !(response instanceof HttpServletResponse httpRes)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpReq.getSession(true);
        String expectedToken = (String) session.getAttribute(SESSION_ATTR);
        if (expectedToken == null || expectedToken.isBlank()) {
            expectedToken = generateToken();
            session.setAttribute(SESSION_ATTR, expectedToken);
        }

        String method = httpReq.getMethod() == null ? "GET" : httpReq.getMethod().toUpperCase();
        if (!SAFE_METHODS.contains(method)) {
            String provided = httpReq.getParameter(FORM_PARAM);
            if (provided == null || provided.isBlank()) {
                provided = httpReq.getHeader(HEADER_NAME);
            }
            if (provided == null || !constantTimeEquals(expectedToken, provided)) {
                httpRes.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing CSRF token");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private static String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static boolean constantTimeEquals(String expected, String provided) {
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8)
        );
    }
}
