package ma.ensam.bankcore.core.application.messaging;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.jms.DeliveryMode;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSProducer;
import jakarta.jms.Queue;
import jakarta.jms.Topic;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;

import java.util.Objects;

/**
 * Publication JMS persistante des événements métier sur la Queue {@code TransferQueue}
 * (traitement fiable/DLQ) et sur le Topic {@code BusinessEventsTopic} (diffusion pub/sub).
 */
@Stateless
public class JmsTransferEventPublisher implements TransferEventPublisher {

    @Inject
    private JMSContext jmsContext;

    @Resource(mappedName = "java:/jms/queue/TransferQueue")
    private Queue transferQueue;

    @Resource(mappedName = "java:/jms/topic/BusinessEventsTopic")
    private Topic businessEventsTopic;

    public JmsTransferEventPublisher() {
    }

    public JmsTransferEventPublisher(JMSContext jmsContext, Queue transferQueue) {
        this(jmsContext, transferQueue, null);
    }

    public JmsTransferEventPublisher(JMSContext jmsContext, Queue transferQueue, Topic businessEventsTopic) {
        this.jmsContext = Objects.requireNonNull(jmsContext, "jmsContext is required");
        this.transferQueue = Objects.requireNonNull(transferQueue, "transferQueue is required");
        this.businessEventsTopic = businessEventsTopic;
    }

    @Override
    public void publish(TransferEventDto event) {
        Objects.requireNonNull(event, "event is required");
        JMSProducer producer = jmsContext.createProducer()
                .setDeliveryMode(DeliveryMode.PERSISTENT);
        if (event.getCorrelationId() != null && !event.getCorrelationId().isBlank()) {
            producer.setJMSCorrelationID(event.getCorrelationId());
        }
        if (event.getEventId() != null) {
            producer.setProperty("eventId", event.getEventId());
        }
        if (event.getEventType() != null) {
            producer.setProperty("eventType", event.getEventType());
        }
        if (event.getSchemaVersion() != null) {
            producer.setProperty("schemaVersion", event.getSchemaVersion());
        }
        producer.send(transferQueue, event);
        if (businessEventsTopic != null) {
            producer.send(businessEventsTopic, event);
        }
    }
}
