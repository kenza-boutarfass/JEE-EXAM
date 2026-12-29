package ma.ensam.bankcore.core.application.messaging;

import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;

@FunctionalInterface
public interface TransferEventPublisher {
    void publish(TransferEventDto event);
}
