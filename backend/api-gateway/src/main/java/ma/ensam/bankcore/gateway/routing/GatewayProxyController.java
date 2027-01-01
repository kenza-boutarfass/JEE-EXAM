package ma.ensam.bankcore.gateway.routing;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import ma.ensam.bankcore.gateway.security.CorrelationIdFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GatewayProxyController {

    private static final Set<String> HOP_BY_HOP_HEADERS = Set.of(
            "connection", "keep-alive", "proxy-authenticate", "proxy-authorization",
            "te", "trailers", "transfer-encoding", "upgrade", "host", "content-length"
    );

    private final RouteResolver routeResolver;
    private final HttpClient httpClient;

    public GatewayProxyController(RouteResolver routeResolver) {
        this.routeResolver = routeResolver;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    @RequestMapping("/api/v1/**")
    public ResponseEntity<byte[]> proxy(HttpServletRequest request, @RequestBody(required = false) byte[] body)
            throws IOException, InterruptedException {
        String path = request.getRequestURI();
        String query = request.getQueryString();
        String targetBase = routeResolver.resolveBaseUrl(path);
        String targetUrl = targetBase + path + (query == null || query.isBlank() ? "" : "?" + query);

        HttpRequest.BodyPublisher publisher = (body == null || body.length == 0)
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofByteArray(body);

        HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                .uri(URI.create(targetUrl))
                .timeout(Duration.ofSeconds(15))
                .method(request.getMethod(), publisher);

        var headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            if (!HOP_BY_HOP_HEADERS.contains(name.toLowerCase())) {
                reqBuilder.header(name, request.getHeader(name));
            }
        }

        String correlationId = (String) request.getAttribute(CorrelationIdFilter.CORRELATION_ID_HEADER);
        if (correlationId != null && !correlationId.isBlank()) {
            reqBuilder.setHeader(CorrelationIdFilter.CORRELATION_ID_HEADER, correlationId);
        }

        HttpResponse<byte[]> upstream = httpClient.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofByteArray());

        HttpHeaders responseHeaders = new HttpHeaders();
        for (var entry : upstream.headers().map().entrySet()) {
            String key = entry.getKey();
            if (key == null || HOP_BY_HOP_HEADERS.contains(key.toLowerCase())) {
                continue;
            }
            if ("set-cookie".equalsIgnoreCase(key)) {
                for (String cookie : entry.getValue()) {
                    responseHeaders.add(HttpHeaders.SET_COOKIE, hardenCookie(cookie));
                }
            } else {
                responseHeaders.put(key, List.copyOf(entry.getValue()));
            }
        }

        return ResponseEntity.status(upstream.statusCode())
                .headers(responseHeaders)
                .body(upstream.body());
    }

    static String hardenCookie(String rawCookie) {
        String lower = rawCookie.toLowerCase();
        StringBuilder sb = new StringBuilder(rawCookie);
        if (!lower.contains("httponly")) {
            sb.append("; HttpOnly");
        }
        if (!lower.contains("secure")) {
            sb.append("; Secure");
        }
        if (!lower.contains("samesite")) {
            sb.append("; SameSite=Lax");
        }
        return sb.toString();
    }
}
