package ma.ensam.bankcore.gateway.routing;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RouteResolver {

    private final String coreUrl;
    private final String cardUrl;
    private final String fraudUrl;
    private final String complianceUrl;
    private final String notificationUrl;

    public RouteResolver(
            @Value("${bankcore.gateway.routes.core-url:http://bankcore-core:8080}") String coreUrl,
            @Value("${bankcore.gateway.routes.card-url:http://card-service:8084}") String cardUrl,
            @Value("${bankcore.gateway.routes.fraud-url:http://fraud-service:8085}") String fraudUrl,
            @Value("${bankcore.gateway.routes.compliance-url:http://compliance-service:8087}") String complianceUrl,
            @Value("${bankcore.gateway.routes.notification-url:http://notification-service:8080}") String notificationUrl
    ) {
        this.coreUrl = trimTrailingSlash(coreUrl);
        this.cardUrl = trimTrailingSlash(cardUrl);
        this.fraudUrl = trimTrailingSlash(fraudUrl);
        this.complianceUrl = trimTrailingSlash(complianceUrl);
        this.notificationUrl = trimTrailingSlash(notificationUrl);
    }

    public String resolveBaseUrl(String requestPath) {
        if (requestPath == null) {
            return coreUrl;
        }
        if (requestPath.startsWith("/api/v1/cards")) {
            return cardUrl;
        }
        if (requestPath.startsWith("/api/v1/fraud")) {
            return fraudUrl;
        }
        if (requestPath.startsWith("/api/v1/compliance")) {
            return complianceUrl;
        }
        if (requestPath.startsWith("/api/v1/notifications")) {
            return notificationUrl;
        }
        return coreUrl;
    }

    private static String trimTrailingSlash(String url) {
        return url != null && url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
