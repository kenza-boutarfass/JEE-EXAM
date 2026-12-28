package ma.ensam.bankcore.core.domain.entity;

public enum TransferStatus {
    DRAFT,
    AWAITING_CODE,
    AWAITING_APPROVALS,
    EXECUTED,
    REJECTED,
    CANCELLED,
    INSUFFICIENT_FUNDS
}
