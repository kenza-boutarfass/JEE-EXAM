package ma.ensam.bankcore.notification;

import jakarta.ejb.MessageDrivenContext;
import jakarta.jms.Message;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TransferNotificationMDBTest {
    private static final Instant FIXED_NOW = Instant.parse("2026-06-01T10:00:00Z");

    private NotificationProcessor processor;
    private MessageDrivenContext mdbContext;
    private TransferNotificationMDB mdb;

    @BeforeEach
    void setUp() {
        processor = new NotificationProcessor(Clock.fixed(FIXED_NOW, ZoneOffset.UTC));
        mdbContext = mock(MessageDrivenContext.class);
        mdb = new TransferNotificationMDB(processor, mdbContext);
    }

    @Test
    void validRejectionEventProducesSimulatedNotificationWithCorrelationId() throws Exception {
        TransferEventDto event = new TransferEventDto(
                "scheduled-10-rejected-rm01",
                "corr-scheduled-10",
                "TRANSFER_REJECTED_INSUFFICIENT_FUNDS",
                "10",
                "3",
                "100",
                "200",
                new BigDecimal("500.00"),
                "MAD",
                "REJECTED",
                "Insufficient funds after 24-hour retry window",
                FIXED_NOW
        );
        Message message = mock(Message.class);
        when(message.getJMSCorrelationID()).thenReturn("corr-scheduled-10");
        when(message.isBodyAssignableTo(TransferEventDto.class)).thenReturn(true);
        when(message.getBody(TransferEventDto.class)).thenReturn(event);

        mdb.onMessage(message);

        assertTrue(processor.hasProcessed("scheduled-10-rejected-rm01"));
        assertEquals(1, processor.processedNotifications().size());
        NotificationRecord record = processor.processedNotifications().iterator().next();
        assertEquals("corr-scheduled-10", record.correlationId());
        assertTrue(record.summary().contains("rejeté après 24 h"));
        verify(mdbContext, never()).setRollbackOnly();
    }

    @Test
    void redeliveredEventWithSameEventIdIsIgnoredIdempotently() {
        TransferEventDto event = new TransferEventDto(
                "scheduled-11-exec-1",
                "corr-scheduled-11",
                "TRANSFER_EXECUTED",
                "11",
                "3",
                "100",
                "200",
                new BigDecimal("250.00"),
                "MAD",
                "EXECUTED",
                "Scheduled transfer executed successfully",
                FIXED_NOW
        );

        assertTrue(processor.process(event, "corr-scheduled-11"));
        assertFalse(processor.process(event, "corr-scheduled-11"));
        assertEquals(1, processor.processedNotifications().size());
    }

    @Test
    void invalidPayloadTriggersRollbackSoBrokerRoutesToDlq() throws Exception {
        Message message = mock(Message.class);
        when(message.getJMSCorrelationID()).thenReturn("corr-bad-1");
        when(message.isBodyAssignableTo(TransferEventDto.class)).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> mdb.onMessage(message));
        verify(mdbContext).setRollbackOnly();
        assertEquals(0, processor.processedNotifications().size());
    }

    @Test
    void eventWithoutEventIdTriggersRollbackForDlq() throws Exception {
        TransferEventDto invalid = new TransferEventDto(
                "",
                "corr-bad-2",
                "TRANSFER_EXECUTED",
                "12",
                "3",
                "100",
                "200",
                new BigDecimal("100.00"),
                "MAD",
                "EXECUTED",
                null,
                FIXED_NOW
        );
        Message message = mock(Message.class);
        when(message.getJMSCorrelationID()).thenReturn("corr-bad-2");
        when(message.isBodyAssignableTo(TransferEventDto.class)).thenReturn(true);
        when(message.getBody(TransferEventDto.class)).thenReturn(invalid);

        assertThrows(IllegalStateException.class, () -> mdb.onMessage(message));
        verify(mdbContext).setRollbackOnly();
    }
}
