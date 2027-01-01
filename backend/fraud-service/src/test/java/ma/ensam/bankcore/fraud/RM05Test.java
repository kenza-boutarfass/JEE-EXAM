package ma.ensam.bankcore.fraud;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import ma.ensam.bankcore.fraud.domain.FraudAlertStatus;
import ma.ensam.bankcore.fraud.dto.FraudDtos.AlertTransitionRequest;
import ma.ensam.bankcore.fraud.dto.FraudDtos.AnalysisResponse;
import ma.ensam.bankcore.fraud.dto.FraudDtos.FraudAlertResponse;
import ma.ensam.bankcore.fraud.dto.FraudDtos.OperationAnalysisRequest;
import ma.ensam.bankcore.fraud.service.CardBlockingClient;
import ma.ensam.bankcore.fraud.service.FraudDetectionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:frauddb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "bankcore.fraud.jms.enabled=false",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jms.artemis.ArtemisAutoConfiguration,org.springframework.boot.autoconfigure.jms.JmsAutoConfiguration"
})
class RM05Test {

    @Autowired
    private FraudDetectionService fraudDetectionService;

    @MockBean
    private CardBlockingClient cardBlockingClient;

    @Test
    void amountAboveTenTimesAverageTriggersAlertUnderOneMinuteAndBlocksCard() {
        when(cardBlockingClient.blockCardPreventively(eq(401L), anyString())).thenReturn(true);

        Instant base = Instant.parse("2026-12-31T10:00:00Z");
        // Seed normal operations: average = 500 MAD
        AnalysisResponse op1 = fraudDetectionService.analyzeOperation(new OperationAnalysisRequest(
                "OP-NORM-1", 101L, 401L, new BigDecimal("400.00"), "MAD", "MA", "Supermarket", base
        ));
        AnalysisResponse op2 = fraudDetectionService.analyzeOperation(new OperationAnalysisRequest(
                "OP-NORM-2", 101L, 401L, new BigDecimal("600.00"), "MAD", "MA", "Pharmacy", base.plus(2, ChronoUnit.HOURS)
        ));
        assertThat(op1.suspicious()).isFalse();
        assertThat(op2.suspicious()).isFalse();

        // Suspicious spike: 6000 MAD > 10 * 500 MAD
        AnalysisResponse spike = fraudDetectionService.analyzeOperation(new OperationAnalysisRequest(
                "OP-SPIKE-1", 101L, 401L, new BigDecimal("6000.00"), "MAD", "MA", "LuxuryStore", base.plus(4, ChronoUnit.HOURS)
        ));

        assertThat(spike.suspicious()).isTrue();
        assertThat(spike.riskScore()).isGreaterThanOrEqualTo(70);
        assertThat(spike.reason()).contains("AMOUNT_GT_10X_AVG");
        assertThat(spike.alert()).isNotNull();
        assertThat(spike.alert().status()).isEqualTo(FraudAlertStatus.DETECTEE);
        assertThat(spike.alert().preventiveCardBlocked()).isTrue();
        assertThat(spike.alert().notifiedAt()).isNotNull();
        assertThat(spike.alert().notificationDelayMs()).isLessThan(60_000L);

        verify(cardBlockingClient, times(1)).blockCardPreventively(eq(401L), anyString());

        // Idempotence: re-analyzing the same operationRef does not re-trigger card blocking
        AnalysisResponse replay = fraudDetectionService.analyzeOperation(new OperationAnalysisRequest(
                "OP-SPIKE-1", 101L, 401L, new BigDecimal("6000.00"), "MAD", "MA", "LuxuryStore", base.plus(4, ChronoUnit.HOURS)
        ));
        assertThat(replay.operationId()).isEqualTo(spike.operationId());
        verify(cardBlockingClient, times(1)).blockCardPreventively(eq(401L), anyString());
    }

    @Test
    void threeDistinctCountriesWithinOneHourTriggersFraudAndPreventiveBlock() {
        when(cardBlockingClient.blockCardPreventively(eq(402L), anyString())).thenReturn(true);

        Instant t0 = Instant.parse("2026-12-31T14:00:00Z");
        AnalysisResponse c1 = fraudDetectionService.analyzeOperation(new OperationAnalysisRequest(
                "OP-GEO-1", 102L, 402L, new BigDecimal("200.00"), "MAD", "MA", "Cafe Casablanca", t0
        ));
        AnalysisResponse c2 = fraudDetectionService.analyzeOperation(new OperationAnalysisRequest(
                "OP-GEO-2", 102L, 402L, new BigDecimal("250.00"), "MAD", "FR", "Paris Bistro", t0.plus(20, ChronoUnit.MINUTES)
        ));
        assertThat(c1.suspicious()).isFalse();
        assertThat(c2.suspicious()).isFalse();

        // 3rd distinct country within 45 minutes -> RM-05 trigger
        AnalysisResponse c3 = fraudDetectionService.analyzeOperation(new OperationAnalysisRequest(
                "OP-GEO-3", 102L, 402L, new BigDecimal("220.00"), "MAD", "US", "NYC Electronics", t0.plus(45, ChronoUnit.MINUTES)
        ));

        assertThat(c3.suspicious()).isTrue();
        assertThat(c3.reason()).contains("MULTI_COUNTRY_1H");
        assertThat(c3.alert()).isNotNull();
        assertThat(c3.alert().preventiveCardBlocked()).isTrue();
        assertThat(c3.alert().notificationDelayMs()).isLessThan(60_000L);
        verify(cardBlockingClient, times(1)).blockCardPreventively(eq(402L), anyString());
    }

    @Test
    void alertLifecycleFollowsStrictF20Transitions() {
        when(cardBlockingClient.blockCardPreventively(eq(403L), anyString())).thenReturn(true);

        Instant t0 = Instant.parse("2026-12-31T16:00:00Z");
        fraudDetectionService.analyzeOperation(new OperationAnalysisRequest(
                "OP-LC-1", 103L, 403L, new BigDecimal("100.00"), "MAD", "MA", "Shop A", t0
        ));
        AnalysisResponse suspicious = fraudDetectionService.analyzeOperation(new OperationAnalysisRequest(
                "OP-LC-2", 103L, 403L, new BigDecimal("5000.00"), "MAD", "MA", "Shop B", t0.plus(10, ChronoUnit.MINUTES)
        ));
        Long alertId = suspicious.alert().id();

        // Invalid direct transition DETECTEE -> CLOTUREE must be rejected
        assertThatThrownBy(() -> fraudDetectionService.transitionAlert(
                alertId,
                new AlertTransitionRequest(FraudAlertStatus.CLOTUREE, "analyste-01", "skip")
        )).isInstanceOf(IllegalStateException.class);

        // Valid workflow: DETECTEE -> EN_ANALYSE -> CONFIRMEE -> CLOTUREE
        FraudAlertResponse inAnalysis = fraudDetectionService.transitionAlert(
                alertId,
                new AlertTransitionRequest(FraudAlertStatus.EN_ANALYSE, "analyste-01", "Investigation started")
        );
        assertThat(inAnalysis.status()).isEqualTo(FraudAlertStatus.EN_ANALYSE);

        FraudAlertResponse confirmed = fraudDetectionService.transitionAlert(
                alertId,
                new AlertTransitionRequest(FraudAlertStatus.CONFIRMEE, "analyste-01", "Client confirmed unauthorized charge")
        );
        assertThat(confirmed.status()).isEqualTo(FraudAlertStatus.CONFIRMEE);

        FraudAlertResponse closed = fraudDetectionService.transitionAlert(
                alertId,
                new AlertTransitionRequest(FraudAlertStatus.CLOTUREE, "analyste-01", "Card permanently replaced")
        );
        assertThat(closed.status()).isEqualTo(FraudAlertStatus.CLOTUREE);
        assertThat(closed.analystUsername()).isEqualTo("analyste-01");
    }
}
