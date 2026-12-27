package ma.ensam.bankcore.notification;

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;

import java.util.logging.Level;
import java.util.logging.Logger;

@MessageDriven(activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/queue/TransferQueue"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Queue"),
    @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")
})
public class TransferNotificationMDB implements MessageListener {

    private static final Logger LOGGER = Logger.getLogger(TransferNotificationMDB.class.getName());

    @Override
    public void onMessage(Message message) {
        try {
            if (message.isBodyAssignableTo(TransferEventDto.class)) {
                TransferEventDto event = message.getBody(TransferEventDto.class);
                LOGGER.info("Notification reçue pour le virement : " + event.getTransferId() + 
                            " Statut : " + event.getStatus());
                
                // Ici, nous simulerons l'envoi d'une notification
                LOGGER.info("Envoi de la notification au client pour le virement " + event.getTransferId());
            } else {
                LOGGER.warning("Message reçu avec un type inattendu : " + message.getClass().getName());
            }
        } catch (JMSException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors du traitement de la notification JMS", e);
        }
    }
}
