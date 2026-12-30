package ma.ensam.bankcore.core.application;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import ma.ensam.bankcore.core.application.exception.DebtRatioExceededException;
import ma.ensam.bankcore.core.application.exception.InvalidCreditRequestException;
import ma.ensam.bankcore.core.application.exception.InvalidCreditStateException;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.CreditApplicationStatus;
import ma.ensam.bankcore.core.domain.entity.FamilyStatus;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.dto.credit.AmortizationLineDto;
import ma.ensam.bankcore.core.dto.credit.CreditApplicationCreateDto;
import ma.ensam.bankcore.core.dto.credit.CreditApplicationResponseDto;
import ma.ensam.bankcore.core.dto.credit.CreditDecisionRequestDto;
import ma.ensam.bankcore.core.dto.credit.CreditSimulationRequestDto;
import ma.ensam.bankcore.core.dto.credit.CreditSimulationResponseDto;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;
import ma.ensam.bankcore.core.support.MutableClock;
import ma.ensam.bankcore.core.support.TestMigrations;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests RM-02 et F-11 à F-14 :
 * - simulation BigDecimal et tableau d'amortissement exact,
 * - seuils d'endettement <= 40 %, 40–45 % (dérogation directeur justifiée + alerte analyste) et > 45 % (refus),
 * - interdiction d'auto-validation et ordre strict conseiller -> directeur -> analyste,
 * - génération du contrat PDF.
 */
class RM02Test {
    private static final String JDBC_URL =
            "jdbc:h2:mem:rm02-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL";
    private static final Instant START = Instant.parse("2026-06-15T09:00:00Z");

    private static EntityManagerFactory entityManagerFactory;
    private MutableClock clock;
    private EntityManager entityManager;
    private List<TransferEventDto> publishedEvents;
    private CreditServiceBean creditService;
    private int sequence;

    @BeforeAll
    static void createSchema() throws Exception {
        TestMigrations.apply(JDBC_URL);
        entityManagerFactory = Persistence.createEntityManagerFactory(
                "bankcore-test",
                Map.of("jakarta.persistence.jdbc.url", JDBC_URL)
        );
    }

    @AfterAll
    static void closeEntityManagerFactory() {
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
        }
    }

    @BeforeEach
    void setUp() {
        clock = new MutableClock(START, ZoneOffset.UTC);
        entityManager = entityManagerFactory.createEntityManager();
        entityManager.getTransaction().begin();
        publishedEvents = new ArrayList<>();
        creditService = new CreditServiceBean(
                entityManager,
                publishedEvents::add,
                new ClockProvider(clock)
        );
    }

    @AfterEach
    void tearDown() {
        if (entityManager != null) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            entityManager.close();
        }
    }

    @Test
    void simulationAndAmortizationAreExactWithBigDecimal() {
        // 100 000 MAD sur 12 mois à 6 % annuel -> mensualité standard = 8606.64 MAD
        CreditSimulationResponseDto sim = creditService.simulate(new CreditSimulationRequestDto(
                new BigDecimal("100000.00"),
                MonetaryCurrency.MAD,
                12,
                new BigDecimal("6.00")
        ));

        assertEquals(new BigDecimal("8606.64"), sim.monthlyInstallment());
        assertEquals(12, sim.amortizationSchedule().size());
        AmortizationLineDto last = sim.amortizationSchedule().get(11);
        assertEquals(new BigDecimal("0.00"), last.closingBalance());

        BigDecimal totalPrincipal = sim.amortizationSchedule().stream()
                .map(AmortizationLineDto::principal)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        assertEquals(new BigDecimal("100000.00"), totalPrincipal);
    }

    @Test
    void debtRatioAtOrBelowFortyPercentFollowsOrderedValidationChainWithoutSelfApproval() {
        // Revenu = 10 000 MAD ; crédit 40 000 MAD sur 10 mois à 0 % -> mensualité = 4 000 MAD (exactement 40.0000 %)
        Client client = createClient("10000.00");

        CreditApplicationResponseDto app = creditService.submitApplication(new CreditApplicationCreateDto(
                client.getId(),
                new BigDecimal("40000.00"),
                MonetaryCurrency.MAD,
                10,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                "conseiller-demandeur",
                "Achat véhicule"
        ));

        assertEquals(CreditApplicationStatus.SUBMITTED, app.status());
        assertEquals(new BigDecimal("40.0000"), app.debtRatioPercent());

        // Ordre strict : le directeur ne peut pas valider avant le conseiller
        assertThrows(InvalidCreditStateException.class, () -> creditService.directorDecision(
                app.id(), new CreditDecisionRequestDto("directeur-1", true, "OK")
        ));

        // Auto-validation interdite : le demandeur ne peut pas se valider lui-même
        assertThrows(InvalidCreditRequestException.class, () -> creditService.advisorDecision(
                app.id(), new CreditDecisionRequestDto("conseiller-demandeur", true, "OK")
        ));

        // 1. Conseiller valide
        CreditApplicationResponseDto afterAdvisor = creditService.advisorDecision(
                app.id(), new CreditDecisionRequestDto("conseiller-2", true, "Dossier complet")
        );
        assertEquals(CreditApplicationStatus.ADVISOR_APPROVED, afterAdvisor.status());

        // Le même acteur ne peut pas valider deux étapes
        assertThrows(InvalidCreditRequestException.class, () -> creditService.directorDecision(
                app.id(), new CreditDecisionRequestDto("conseiller-2", true, "Double casquette")
        ));

        // 2. Directeur valide
        CreditApplicationResponseDto afterDirector = creditService.directorDecision(
                app.id(), new CreditDecisionRequestDto("directeur-1", true, "Accord agence")
        );
        assertEquals(CreditApplicationStatus.DIRECTOR_APPROVED, afterDirector.status());

        // 3. Analyste risque valide -> APPROVED
        CreditApplicationResponseDto approved = creditService.analystDecision(
                app.id(), new CreditDecisionRequestDto("analyste-1", true, "Risque maîtrisé")
        );
        assertEquals(CreditApplicationStatus.APPROVED, approved.status());
        assertEquals(3, approved.decisions().size());
        assertFalse(approved.overrideApplied());
        assertTrue(publishedEvents.isEmpty());
    }

    @Test
    void debtRatioBetweenFortyAndFortyFiveIsBlockedUntilJustifiedDirectorOverrideAndAlertsAnalyst() {
        // Revenu = 10 000 MAD ; mensualité = 4 300 MAD (43 000 MAD sur 10 mois à 0 %) -> 43.0000 %
        Client client = createClient("10000.00");

        CreditApplicationResponseDto app = creditService.submitApplication(new CreditApplicationCreateDto(
                client.getId(),
                new BigDecimal("43000.00"),
                MonetaryCurrency.MAD,
                10,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                "directeur-demandeur",
                "Travaux"
        ));

        assertEquals(CreditApplicationStatus.BLOCKED_DEBT_RATIO, app.status());
        assertEquals(new BigDecimal("43.0000"), app.debtRatioPercent());

        // Le conseiller ne peut pas contourner le blocage RM-02
        assertThrows(DebtRatioExceededException.class, () -> creditService.advisorDecision(
                app.id(), new CreditDecisionRequestDto("conseiller-1", true, "OK")
        ));

        // Dérogation sans justification refusée
        assertThrows(InvalidCreditRequestException.class, () -> creditService.directorOverride(
                app.id(), "directeur-agence", "   "
        ));

        // Auto-dérogation par le directeur demandeur refusée
        assertThrows(InvalidCreditRequestException.class, () -> creditService.directorOverride(
                app.id(), "directeur-demandeur", "Client historique solvable avec épargne garantie"
        ));

        // Dérogation justifiée par un autre directeur -> DIRECTOR_APPROVED + alerte analyste JMS
        CreditApplicationResponseDto overridden = creditService.directorOverride(
                app.id(),
                "directeur-agence",
                "Client fidèle depuis 8 ans, épargne nantie couvrant 50% du capital"
        );
        assertEquals(CreditApplicationStatus.DIRECTOR_APPROVED, overridden.status());
        assertTrue(overridden.overrideApplied());
        assertEquals("directeur-agence", overridden.overrideBy());
        assertTrue(overridden.analystAlerted());

        assertEquals(1, publishedEvents.size());
        TransferEventDto alert = publishedEvents.get(0);
        assertEquals("CREDIT_DEBT_OVERRIDE_ALERT", alert.getEventType());
        assertEquals(String.valueOf(app.id()), alert.getTransferId());
        assertEquals("RISK_ANALYST", alert.getBeneficiaryAccountId());

        // L'analyste risque valide ensuite et le contrat PDF est généré (F-14)
        CreditApplicationResponseDto approved = creditService.analystDecision(
                app.id(), new CreditDecisionRequestDto("analyste-risque", true, "Garantie vérifiée")
        );
        assertEquals(CreditApplicationStatus.APPROVED, approved.status());

        byte[] pdfBytes = creditService.generateContractPdf(app.id());
        String pdfText = new String(pdfBytes, StandardCharsets.ISO_8859_1);
        assertTrue(pdfText.startsWith("%PDF-1.4"));
        assertTrue(pdfText.contains("%%EOF"));
        assertTrue(pdfText.contains(client.getCin()));
        assertTrue(pdfText.contains("Derogation RM-02  : OUI par directeur-agence"));
    }

    @Test
    void debtRatioAboveFortyFivePercentIsRejectedAndCannotBeOverriddenEvenByDirector() {
        // Revenu = 10 000 MAD ; mensualité = 4 600 MAD (46 000 MAD sur 10 mois à 0 %) -> 46.0000 %
        Client client = createClient("10000.00");

        CreditApplicationResponseDto app = creditService.submitApplication(new CreditApplicationCreateDto(
                client.getId(),
                new BigDecimal("46000.00"),
                MonetaryCurrency.MAD,
                10,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                "conseiller-1",
                "Crédit excessif"
        ));

        assertEquals(CreditApplicationStatus.REJECTED, app.status());
        assertEquals(new BigDecimal("46.0000"), app.debtRatioPercent());

        // Même un directeur ne peut pas forcer au-delà de 45 %
        assertThrows(DebtRatioExceededException.class, () -> creditService.directorOverride(
                app.id(), "directeur-agence", "Tentative de forçage au-delà de 45%"
        ));
        assertTrue(publishedEvents.isEmpty());
    }

    private Client createClient(String monthlyIncome) {
        sequence++;
        Client client = new Client(
                "Youssef",
                "Alami",
                "RM02-" + sequence,
                new Money(new BigDecimal(monthlyIncome), MonetaryCurrency.MAD),
                FamilyStatus.MARRIED,
                "PREMIUM"
        );
        entityManager.persist(client);
        entityManager.flush();
        return client;
    }
}
