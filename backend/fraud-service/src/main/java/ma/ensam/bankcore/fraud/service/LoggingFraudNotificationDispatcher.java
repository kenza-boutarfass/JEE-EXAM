package ma.ensam.bankcore.fraud.service;

import java.time.Instant;
import ma.ensam.bankcore.fraud.domain.FraudAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingFraudNotificationDispatcher implements FraudNotificationDispatcher {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingFraudNotificationDispatcher.class);

    @Override
    public Instant dispatchRealtimeAndEmail(FraudAlert alert) {
        Instant notifiedAt = Instant.now();
        LOGGER.warn(
                "RM-05 FRAUD NOTIFICATION [REALTIME+EMAIL] alertId={} clientId={} cardId={} score={} reason={}",
                alert.getId(),
                alert.getClientId(),
                alert.getCardId(),
                alert.getRiskScore(),
                alert.getReason()
        );
        return notifiedAt;
    }
}
