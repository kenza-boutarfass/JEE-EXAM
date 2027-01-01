package ma.ensam.bankcore.gateway.security;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * S-14 : Limitation de débit à 100 requêtes/minute/utilisateur sur les API publiques,
 * adossée à Redis avec repli mémoire résilient si Redis n'est pas joignable.
 */
@Service
public class RateLimiterService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RateLimiterService.class);

    public record RateLimitDecision(boolean allowed, int limit, long remaining, long resetSeconds) {
    }

    private final int requestsPerMinute;
    private final boolean useRedis;
    private final StringRedisTemplate redisTemplate;
    private final ConcurrentHashMap<String, AtomicLong> localCounters = new ConcurrentHashMap<>();

    public RateLimiterService(
            @Value("${bankcore.gateway.rate-limit.requests-per-minute:100}") int requestsPerMinute,
            @Value("${bankcore.gateway.rate-limit.use-redis:true}") boolean useRedis,
            ObjectProvider<StringRedisTemplate> redisTemplateProvider
    ) {
        this.requestsPerMinute = requestsPerMinute;
        this.useRedis = useRedis;
        this.redisTemplate = redisTemplateProvider.getIfAvailable();
    }

    public RateLimitDecision checkAndConsume(String userKey) {
        long epochMinute = Instant.now().getEpochSecond() / 60;
        long secondsIntoMinute = Instant.now().getEpochSecond() % 60;
        long resetSeconds = 60 - secondsIntoMinute;
        String bucketKey = "bankcore:ratelimit:" + userKey + ":" + epochMinute;

        long count = incrementCounter(bucketKey);
        boolean allowed = count <= requestsPerMinute;
        long remaining = Math.max(0L, requestsPerMinute - count);
        return new RateLimitDecision(allowed, requestsPerMinute, remaining, resetSeconds);
    }

    public void resetLocalCounters() {
        localCounters.clear();
    }

    private long incrementCounter(String bucketKey) {
        if (useRedis && redisTemplate != null) {
            try {
                Long current = redisTemplate.opsForValue().increment(bucketKey);
                if (current != null && current == 1L) {
                    redisTemplate.expire(bucketKey, Duration.ofSeconds(65));
                }
                if (current != null) {
                    return current;
                }
            } catch (Exception ex) {
                LOGGER.warn("Redis unavailable for rate limiting, falling back to local counter: {}", ex.getMessage());
            }
        }
        return localCounters.computeIfAbsent(bucketKey, k -> new AtomicLong(0L)).incrementAndGet();
    }
}
