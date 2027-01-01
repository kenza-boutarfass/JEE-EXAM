package ma.ensam.bankcore.compliance;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import jakarta.xml.ws.Endpoint;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import ma.ensam.bankcore.centralbank.CentralBankScoringServiceImpl;
import ma.ensam.bankcore.compliance.domain.KycStatus;
import ma.ensam.bankcore.compliance.domain.ScoringStatus;
import ma.ensam.bankcore.compliance.dto.ComplianceDtos.CreditScoringRequest;
import ma.ensam.bankcore.compliance.dto.ComplianceDtos.CreditScoringResponse;
import ma.ensam.bankcore.compliance.dto.ComplianceDtos.KycRequest;
import ma.ensam.bankcore.compliance.dto.ComplianceDtos.KycResponse;
import ma.ensam.bankcore.compliance.service.ComplianceService;
import ma.ensam.bankcore.compliance.soap.CentralBankCircuitBreaker;
import ma.ensam.bankcore.compliance.soap.JaxWsCentralBankClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:compliancedb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "bankcore.compliance.reevaluation-fixed-delay-ms=3600000"
})
class RM03Test {

    @Autowired
    private ComplianceService complianceService;

    @Autowired
    private JaxWsCentralBankClient soapClient;

    @Autowired
    private CentralBankCircuitBreaker circuitBreaker;

    private HttpServer soapServer;
    private Endpoint soapEndpoint;
    private int soapPort;

    @BeforeEach
    void startSoapServer() throws Exception {
        circuitBreaker.reset();
        soapServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        soapPort = soapServer.getAddress().getPort();
        soapEndpoint = Endpoint.create(new CentralBankScoringServiceImpl());
        soapEndpoint.publish(soapServer.createContext("/ws/central-bank"));
        soapServer.start();
        soapClient.setWsdlUrl("http://127.0.0.1:" + soapPort + "/ws/central-bank?wsdl");
    }

    @AfterEach
    void stopSoapServer() {
        if (soapEndpoint != null) {
            soapEndpoint.stop();
        }
        if (soapServer != null) {
            soapServer.stop(0);
        }
    }

    @Test
    void realJaxWsSoapScoringEnforcesBlacklistScoreAndExposureLimits() {
        // 1. Clean client -> APPROUVE
        CreditScoringResponse approved = complianceService.evaluateCredit(new CreditScoringRequest(
                "CR-OK-1", 10L, "AB123456", new BigDecimal("100000.00"), new BigDecimal("50000.00")
        ));
        assertThat(approved.status()).isEqualTo(ScoringStatus.APPROUVE);
        assertThat(approved.centralBankScore()).isEqualTo(760);
        assertThat(approved.blacklisted()).isFalse();
        assertThat(approved.centralBankRef()).startsWith("BAM-");

        // 2. Blacklisted client -> REFUSE_LISTE_NOIRE
        CreditScoringResponse blacklisted = complianceService.evaluateCredit(new CreditScoringRequest(
                "CR-BL-1", 11L, "BL999001", new BigDecimal("50000.00"), BigDecimal.ZERO
        ));
        assertThat(blacklisted.status()).isEqualTo(ScoringStatus.REFUSE_LISTE_NOIRE);
        assertThat(blacklisted.blacklisted()).isTrue();

        // 3. Low score (< 550) -> REFUSE_SCORE_INSUFFISANT
        CreditScoringResponse lowScore = complianceService.evaluateCredit(new CreditScoringRequest(
                "CR-LOW-1", 12L, "LOW55511", new BigDecimal("20000.00"), BigDecimal.ZERO
        ));
        assertThat(lowScore.status()).isEqualTo(ScoringStatus.REFUSE_SCORE_INSUFFISANT);
        assertThat(lowScore.centralBankScore()).isLessThan(550);

        // 4. Total exposure > maxAllowedExposure (150 000) -> REFUSE_PLAFOND_ENCOURS
        CreditScoringResponse overCap = complianceService.evaluateCredit(new CreditScoringRequest(
                "CR-CAP-1", 13L, "CAP88811", new BigDecimal("100000.00"), new BigDecimal("80000.00")
        ));
        assertThat(overCap.status()).isEqualTo(ScoringStatus.REFUSE_PLAFOND_ENCOURS);
    }

    @Test
    void centralBankOutageSetsPendingStatusAndReevaluatesAutomaticallyOnRecovery() {
        // Point client to an unreachable port to simulate Central Bank SOAP outage
        soapClient.setWsdlUrl("http://127.0.0.1:1/ws/central-bank?wsdl");

        CreditScoringResponse pending = complianceService.evaluateCredit(new CreditScoringRequest(
                "CR-OUTAGE-1", 20L, "CD777888", new BigDecimal("80000.00"), new BigDecimal("10000.00")
        ));
        assertThat(pending.status()).isEqualTo(ScoringStatus.EN_ATTENTE_BANQUE_CENTRALE);
        assertThat(pending.centralBankScore()).isNull();

        // Central Bank recovers -> restore live SOAP WSDL URL & trigger scheduled re-evaluation
        soapClient.setWsdlUrl("http://127.0.0.1:" + soapPort + "/ws/central-bank?wsdl");
        circuitBreaker.reset();

        int resolved = complianceService.reevaluatePendingCentralBankRequests();
        assertThat(resolved).isGreaterThanOrEqualTo(1);

        CreditScoringResponse afterRecovery = complianceService.listScorings(ScoringStatus.APPROUVE).stream()
                .filter(r -> "CR-OUTAGE-1".equals(r.creditRequestRef()))
                .findFirst()
                .orElseThrow();
        assertThat(afterRecovery.status()).isEqualTo(ScoringStatus.APPROUVE);
        assertThat(afterRecovery.retryCount()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void kycNonCompliantTrackingAndRegulatoryPdfExportWork() {
        KycResponse ok = complianceService.verifyKyc(new KycRequest(
                30L, "EF111222", "Salma Benali", true, true, true
        ));
        assertThat(ok.status()).isEqualTo(KycStatus.CONFORME);

        KycResponse ko = complianceService.verifyKyc(new KycRequest(
                31L, "GH333444", "Youssef Alaoui", true, false, false
        ));
        assertThat(ko.status()).isEqualTo(KycStatus.NON_CONFORME);
        assertThat(ko.missingItems()).contains("JUSTIFICATIF_DOMICILE", "JUSTIFICATIF_REVENUS");
        assertThat(complianceService.listNonCompliantKyc()).anyMatch(k -> k.clientId().equals(31L));

        byte[] pdf = complianceService.generateRegulatoryPdf();
        String header = new String(pdf, 0, Math.min(pdf.length, 8), StandardCharsets.ISO_8859_1);
        assertThat(header).startsWith("%PDF-1.4");
        assertThat(pdf.length).isGreaterThan(300);
    }
}
