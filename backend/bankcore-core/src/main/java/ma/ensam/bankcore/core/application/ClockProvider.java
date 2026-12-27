package ma.ensam.bankcore.core.application;

import java.io.Serializable;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

/**
 * Horloge injectable dans les services de virement : temps réel en runtime,
 * horloge figée dans les tests RM-06/RM-01.
 */
public class ClockProvider implements Serializable {
    private final Clock clock;

    public ClockProvider() {
        this(Clock.systemUTC());
    }

    public ClockProvider(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock is required");
    }

    public Instant now() {
        return Instant.now(clock);
    }
}
