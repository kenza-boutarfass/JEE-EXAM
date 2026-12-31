package ma.ensam.bankcore.core.application;

import jakarta.ejb.AsyncResult;
import jakarta.ejb.Asynchronous;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import ma.ensam.bankcore.core.application.messaging.TransferEventPublisher;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;

import java.util.Objects;
import java.util.concurrent.Future;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Dispatch asynchrone (@Asynchronous) des événements de notification non bloquants.
 */
@Stateless
public class AsyncNotificationServiceBean {
    private static final Logger LOGGER = Logger.getLogger(AsyncNotificationServiceBean.class.getName());

    @EJB
    private TransferEventPublisher eventPublisher;

    public AsyncNotificationServiceBean() {
    }

    public AsyncNotificationServiceBean(TransferEventPublisher eventPublisher) {
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "eventPublisher is required");
    }

    @Asynchronous
    public Future<Boolean> dispatchAsync(TransferEventDto event) {
        try {
            if (eventPublisher != null) {
                eventPublisher.publish(event);
            }
            return new AsyncResult<>(true);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Async notification dispatch failed for event " + event.getEventId(), e);
            return new AsyncResult<>(false);
        }
    }
}
