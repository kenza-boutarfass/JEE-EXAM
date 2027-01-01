package ma.ensam.bankcore.gateway.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import ma.ensam.bankcore.gateway.security.RateLimiterService.RateLimitDecision;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
public class RateLimitingFilter extends OncePerRequestFilter {

    private final RateLimiterService rateLimiterService;
    private final ObjectMapper objectMapper;

    public RateLimitingFilter(RateLimiterService rateLimiterService, ObjectMapper objectMapper) {
        this.rateLimiterService = rateLimiterService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path == null || !path.startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String userKey = resolveUserKey(request);
        RateLimitDecision decision = rateLimiterService.checkAndConsume(userKey);

        response.setHeader("X-RateLimit-Limit", String.valueOf(decision.limit()));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(decision.remaining()));

        if (!decision.allowed()) {
            response.setStatus(429);
            response.setHeader("Retry-After", String.valueOf(decision.resetSeconds()));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"error\":\"Rate limit exceeded (100 req/min/user)\",\"status\":429}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String resolveUserKey(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7).trim();
            String sub = extractJwtSubject(token);
            if (sub != null && !sub.isBlank()) {
                return "jwt:" + sub;
            }
        }
        String explicitUser = request.getHeader("X-User-Id");
        if (explicitUser != null && !explicitUser.isBlank()) {
            return "user:" + explicitUser.trim();
        }
        return "ip:" + request.getRemoteAddr();
    }

    private String extractJwtSubject(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length < 2) {
                return null;
            }
            byte[] decoded = Base64.getUrlDecoder().decode(parts[1]);
            JsonNode node = objectMapper.readTree(new String(decoded, StandardCharsets.UTF_8));
            if (node.hasNonNull("preferred_username")) {
                return node.get("preferred_username").asText();
            }
            if (node.hasNonNull("sub")) {
                return node.get("sub").asText();
            }
        } catch (Exception ignored) {
            return null;
        }
        return null;
    }
}
