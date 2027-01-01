package ma.ensam.bankcore.fraud.service;

import java.time.Instant;
import ma.ensam.bankcore.fraud.domain.FraudAlert;

public interface FraudNotificationDispatcher {

    Instant dispatchRealtimeAndEmail(FraudAlert alert);
}
