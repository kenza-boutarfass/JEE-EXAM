package ma.ensam.bankcore.core.domain.entity;

public enum ScheduledTransferStatus {
    SCHEDULED,
    PENDING_RETRY,
    EXECUTED,
    REJECTED,
    CANCELLED
}
