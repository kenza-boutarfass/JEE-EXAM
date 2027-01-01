package ma.ensam.bankcore.gateway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ma.ensam.bankcore.gateway.routing.RouteResolver;
import ma.ensam.bankcore.gateway.security.CorrelationIdFilter;
import ma.ensam.bankcore.gateway.security.RateLimiterService;
import ma.ensam.bankcore.gateway.security.RateLimiterService.RateLimitDecision;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "bankcore.gateway.rate-limit.requests-per-minute=100",
        "bankcore.gateway.rate-limit.use-redis=false",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration"
})
class GatewaySecurityAndRateLimitTest {

    @Autowired
    private RateLimiterService rateLimiterService;

    @Autowired
    private RouteResolver routeResolver;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void resetLimiter() {
        rateLimiterService.resetLocalCounters();
    }

    @Test
    void rateLimiterEnforces100RequestsPerMinutePerUser() throws Exception {
        for (int i = 1; i <= 100; i++) {
            RateLimitDecision decision = rateLimiterService.checkAndConsume("user:client-01");
            assertThat(decision.allowed()).isTrue();
            assertThat(decision.limit()).isEqualTo(100);
            assertThat(decision.remaining()).isEqualTo(100 - i);
        }

        // 101st request for client-01 -> blocked
        RateLimitDecision exceeded = rateLimiterService.checkAndConsume("user:client-01");
        assertThat(exceeded.allowed()).isFalse();
        assertThat(exceeded.remaining()).isZero();

        // Independent quota for client-02 -> still allowed
        RateLimitDecision otherUser = rateLimiterService.checkAndConsume("user:client-02");
        assertThat(otherUser.allowed()).isTrue();

        // HTTP 429 verified through MockMvc filter chain
        mockMvc.perform(get("/api/v1/clients").header("X-User-Id", "client-01"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("X-RateLimit-Limit", "100"))
                .andExpect(header().string("X-RateLimit-Remaining", "0"))
                .andExpect(header().exists("Retry-After"))
                .andExpect(header().exists(CorrelationIdFilter.CORRELATION_ID_HEADER))
                .andExpect(header().exists("Strict-Transport-Security"));
    }

    @Test
    void routesResolveToAllBackendMicroservicesAndCore() {
        assertThat(routeResolver.resolveBaseUrl("/api/v1/cards/1/authorize")).contains("card-service");
        assertThat(routeResolver.resolveBaseUrl("/api/v1/fraud/alerts")).contains("fraud-service");
        assertThat(routeResolver.resolveBaseUrl("/api/v1/compliance/scoring/evaluate")).contains("compliance-service");
        assertThat(routeResolver.resolveBaseUrl("/api/v1/notifications/client/1")).contains("notification-service");
        assertThat(routeResolver.resolveBaseUrl("/api/v1/clients")).contains("bankcore-core");
        assertThat(routeResolver.resolveBaseUrl("/api/v1/dashboard/kpis")).contains("bankcore-core");
    }

    @Test
    void actuatorHealthIncludesSecurityAndCorrelationHeaders() throws Exception {
        mockMvc.perform(get("/actuator/health").header(CorrelationIdFilter.CORRELATION_ID_HEADER, "corr-test-123"))
                .andExpect(status().isOk())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, "corr-test-123"))
                .andExpect(header().string("Strict-Transport-Security", "max-age=31536000; includeSubDomains"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"));
    }
}
