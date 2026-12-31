package ma.ensam.bankcore.portal.servlet;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonString;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensam.bankcore.portal.filter.RoleAccessFilter;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;

/**
 * Authentification Keycloak OIDC (S-01) du portail Web.
 */
@WebServlet(urlPatterns = {"/login", "/logout"})
public class LoginServlet extends HttpServlet {
    public static final String SESSION_ACCESS_TOKEN = "ACCESS_TOKEN";
    private static final List<String> BANKCORE_ROLES = List.of(
            "ADMIN", "DIRECTEUR_AGENCE", "ANALYSTE_RISQUE", "CONSEILLER", "CAISSIER", "COMPTABLE", "CLIENT"
    );
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/logout".equals(req.getServletPath())) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            req.setAttribute("flashMessage", "Identifiant et mot de passe requis.");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        String tokenUrl = envOrDefault(
                "BANKCORE_KEYCLOAK_TOKEN_URL",
                "http://keycloak:8080/realms/bankcore/protocol/openid-connect/token"
        );
        String clientId = envOrDefault("BANKCORE_KEYCLOAK_CLIENT_ID", "portal-web");
        String form = "grant_type=password"
                + "&client_id=" + enc(clientId)
                + "&username=" + enc(username.trim())
                + "&password=" + enc(password);

        try {
            HttpRequest tokenReq = HttpRequest.newBuilder()
                    .uri(URI.create(tokenUrl))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .timeout(Duration.ofSeconds(10))
                    .POST(HttpRequest.BodyPublishers.ofString(form))
                    .build();
            HttpResponse<String> tokenRes = HTTP.send(tokenReq, HttpResponse.BodyHandlers.ofString());
            if (tokenRes.statusCode() != 200) {
                req.setAttribute("flashMessage", "Authentification Keycloak refusée (HTTP " + tokenRes.statusCode() + ").");
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }

            String accessToken;
            try (JsonReader reader = Json.createReader(new StringReader(tokenRes.body()))) {
                accessToken = reader.readObject().getString("access_token", "");
            }
            String primaryRole = extractPrimaryRole(accessToken);
            HttpSession session = req.getSession(true);
            session.setAttribute(RoleAccessFilter.SESSION_USER, username.trim());
            session.setAttribute(RoleAccessFilter.SESSION_ROLE, primaryRole);
            session.setAttribute(SESSION_ACCESS_TOKEN, accessToken);
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } catch (Exception e) {
            req.setAttribute("flashMessage", "Erreur de connexion Keycloak : " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }

    private static String extractPrimaryRole(String jwt) {
        try {
            String[] parts = jwt.split("\\.");
            byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
            try (JsonReader reader = Json.createReader(new StringReader(new String(payloadBytes, StandardCharsets.UTF_8)))) {
                JsonObject payload = reader.readObject();
                if (payload.containsKey("realm_access")) {
                    JsonArray roles = payload.getJsonObject("realm_access").getJsonArray("roles");
                    for (String known : BANKCORE_ROLES) {
                        for (var item : roles) {
                            if (item instanceof JsonString s && known.equals(s.getString())) {
                                return known;
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return "CLIENT";
    }

    private static String enc(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8);
    }

    private static String envOrDefault(String key, String fallback) {
        String v = System.getenv(key);
        return v == null || v.isBlank() ? fallback : v.trim();
    }
}
