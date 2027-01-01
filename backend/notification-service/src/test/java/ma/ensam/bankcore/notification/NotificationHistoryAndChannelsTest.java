package ma.ensam.bankcore.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;
import org.junit.jupiter.api.Test;

class NotificationHistoryAndChannelsTest {

    @Test
    void historyTracksUnreadAndReadStatusPerClient() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-31T18:00:00Z"), ZoneOffset.UTC);
        NotificationProcessor processor = new NotificationProcessor(fixedClock);

        TransferEventDto event = new TransferEventDto(
                "evt-f27-1",
                "corr-f27-1",
                "TRANSFER_EXECUTED",
                "1001",
                "42",
                "10",
                "20",
                new BigDecimal("1500.00"),
                "MAD",
                "EXECUTED",
                "Virement execute",
                Instant.parse("2026-12-31T18:00:00Z")
        );

        assertTrue(processor.process(event, "corr-f27-1"));

        List<NotificationRecord> unreadBefore = processor.findByClient("42", true);
        assertEquals(1, unreadBefore.size());
        assertFalse(unreadBefore.get(0).read());

        NotificationRecord marked = processor.markAsRead("evt-f27-1").orElseThrow();
        assertTrue(marked.read());
        assertNotNull(marked.readAt());

        assertTrue(processor.findByClient("42", true).isEmpty());
        assertEquals(1, processor.findByClient("42", false).size());
    }
}
