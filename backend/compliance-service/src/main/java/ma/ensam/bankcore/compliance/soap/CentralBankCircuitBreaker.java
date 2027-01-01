package ma.ensam.bankcore.compliance.soap;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CentralBankCircuitBreaker {

    private final int failureThreshold;
    private final Duration openDuration;
    private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
    private volatile Instant openedUntil;

    public CentralBankCircuitBreaker(
            @Value("${bankcore.compliance.circuit-breaker.failure-threshold:3}") int failureThreshold,
            @Value("${bankcore.compliance.circuit-breaker.open-duration-seconds:30}") long openDurationSeconds
    ) {
        this.failureThreshold = failureThreshold;
        this.openDuration = Duration.ofSeconds(openDurationSeconds);
    }

    public boolean isOpen() {
        Instant until = this.openedUntil;
        if (until == null) {
            return false;
        }
        if (Instant.now().isBefore(until)) {
            return true;
        }
        // Cooldown elapsed -> half-open probe allowed
        this.openedUntil = null;
        return false;
    }

    public void recordSuccess() {
        consecutiveFailures.set(0);
        openedUntil = null;
    }

    public void recordFailure() {
        int failures = consecutiveFailures.incrementAndGet();
        if (failures >= failureThreshold) {
            openedUntil = Instant.now().plus(openDuration);
        }
    }

    public void reset() {
        consecutiveFailures.set(0);
        openedUntil = null;
    }
}
