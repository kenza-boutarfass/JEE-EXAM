package ma.ensam.bankcore.notification;

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Abonné JMS Topic ({@code BusinessEventsTopic}) pour la diffusion temps réel des événements métier.
 */
@MessageDriven(activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/topic/BusinessEventsTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Topic")
})
public class BusinessEventTopicMDB implements MessageListener {
    private static final Logger LOGGER = Logger.getLogger(BusinessEventTopicMDB.class.getName());

    @Override
    public void onMessage(Message message) {
        try {
            if (message.isBodyAssignableTo(TransferEventDto.class)) {
                TransferEventDto event = message.getBody(TransferEventDto.class);
                LOGGER.info("[TOPIC][corr=" + message.getJMSCorrelationID() + "] Événement diffusé : "
                        + event.getEventType() + " #" + event.getTransferId());
            }
        } catch (JMSException e) {
            LOGGER.log(Level.WARNING, "Erreur de lecture sur BusinessEventsTopic", e);
        }
    }
}
