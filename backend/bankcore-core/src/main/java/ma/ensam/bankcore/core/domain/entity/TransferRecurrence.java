package ma.ensam.bankcore.core.domain.entity;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

public enum TransferRecurrence {
    ONE_TIME,
    DAILY,
    WEEKLY,
    MONTHLY;

    public Instant nextOccurrence(Instant current) {
        ZonedDateTime zdt = current.atZone(ZoneOffset.UTC);
        return switch (this) {
            case ONE_TIME -> current;
            case DAILY -> zdt.plusDays(1).toInstant();
            case WEEKLY -> zdt.plusWeeks(1).toInstant();
            case MONTHLY -> zdt.plusMonths(1).toInstant();
        };
    }
}
