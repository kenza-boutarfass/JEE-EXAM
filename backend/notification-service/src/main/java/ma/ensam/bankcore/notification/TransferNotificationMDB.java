package ma.ensam.bankcore.notification;

import jakarta.annotation.Resource;
import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.EJB;
import jakarta.ejb.MessageDriven;
import jakarta.ejb.MessageDrivenContext;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;

import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Consommateur JMS fiable de notification-service.
 * Ne masque jamais les erreurs : en cas d'échec ou de payload invalide, la transaction
 * est annulée (rollback) afin qu'ActiveMQ Artemis applique les reprises bornées puis la DLQ.
 */
@MessageDriven(activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/queue/TransferQueue"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")
})
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class TransferNotificationMDB implements MessageListener {
    private static final Logger LOGGER = Logger.getLogger(TransferNotificationMDB.class.getName());

    @EJB
    private NotificationProcessor processor;

    @Resource
    private MessageDrivenContext messageDrivenContext;

    public TransferNotificationMDB() {
    }

    TransferNotificationMDB(NotificationProcessor processor, MessageDrivenContext messageDrivenContext) {
        this.processor = Objects.requireNonNull(processor, "processor is required");
        this.messageDrivenContext = messageDrivenContext;
    }

    @Override
    public void onMessage(Message message) {
        String correlationId = null;
        try {
            correlationId = message.getJMSCorrelationID();
            if (!message.isBodyAssignableTo(TransferEventDto.class)) {
                throw new IllegalArgumentException(
                        "Unexpected JMS message type: " + message.getClass().getName()
                );
            }
            TransferEventDto event = message.getBody(TransferEventDto.class);
            processor.process(event, correlationId);
        } catch (JMSException | RuntimeException e) {
            LOGGER.log(
                    Level.SEVERE,
                    "[corr=" + correlationId + "] Échec du traitement JMS — rollback pour reprise/DLQ",
                    e
            );
            if (messageDrivenContext != null) {
                messageDrivenContext.setRollbackOnly();
            }
            throw new IllegalStateException("Failed to process JMS notification message", e);
        }
    }
}
