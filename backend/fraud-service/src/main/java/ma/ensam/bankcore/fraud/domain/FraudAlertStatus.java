package ma.ensam.bankcore.fraud.domain;

public enum FraudAlertStatus {
    DETECTEE,
    EN_ANALYSE,
    CONFIRMEE,
    REJETEE,
    CLOTUREE;

    public boolean canTransitionTo(FraudAlertStatus target) {
        return switch (this) {
            case DETECTEE -> target == EN_ANALYSE;
            case EN_ANALYSE -> target == CONFIRMEE || target == REJETEE;
            case CONFIRMEE, REJETEE -> target == CLOTUREE;
            case CLOTUREE -> false;
        };
    }
}
