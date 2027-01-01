package ma.ensam.bankcore.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import ma.ensam.bankcore.core.application.AdvisorQueueService;
import ma.ensam.bankcore.core.application.AdvisorQueueService.ChatMessageDto;
import ma.ensam.bankcore.core.application.AdvisorQueueService.QueueStatusDto;
import ma.ensam.bankcore.core.application.DashboardAnalyticsServiceBean;
import ma.ensam.bankcore.core.application.DashboardAnalyticsServiceBean.DashboardFilter;
import ma.ensam.bankcore.core.application.DashboardAnalyticsServiceBean.DashboardKpiDto;
import ma.ensam.bankcore.core.domain.entity.AccountOperation;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.CurrentAccount;
import ma.ensam.bankcore.core.domain.entity.FamilyStatus;
import ma.ensam.bankcore.core.domain.entity.OperationDirection;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.support.TestMigrations;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AdvisoryAndDashboardTest {

    private static final String JDBC_URL =
            "jdbc:h2:mem:advisory-dashboard-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL";

    private static EntityManagerFactory emf;
    private EntityManager em;

    @BeforeAll
    static void initSchema() throws Exception {
        TestMigrations.apply(JDBC_URL);
        emf = Persistence.createEntityManagerFactory(
                "bankcore-test",
                Map.of("jakarta.persistence.jdbc.url", JDBC_URL)
        );
    }

    @AfterAll
    static void closeFactory() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    @BeforeEach
    void setUp() {
        em = emf.createEntityManager();
    }

    @AfterEach
    void tearDown() {
        if (em != null && em.isOpen()) {
            em.close();
        }
    }

    @Test
    void virtualQueueComputesPositionWaitTimeAndChatHistoryPersists() {
        AdvisorQueueService service = new AdvisorQueueService();

        QueueStatusDto first = service.joinQueue(10L, "conseiller-01");
        assertEquals(1, first.position());
        assertEquals(0, first.estimatedWaitMinutes());
        assertEquals("READY_FOR_ADVISOR", first.status());

        QueueStatusDto second = service.joinQueue(11L, "conseiller-01");
        assertEquals(2, second.position());
        assertEquals(AdvisorQueueService.ESTIMATED_MINUTES_PER_CLIENT, second.estimatedWaitMinutes());
        assertEquals("WAITING", second.status());

        assertTrue(service.leaveQueue(10L, "conseiller-01"));
        QueueStatusDto updatedSecond = service.getQueueStatus(11L, "conseiller-01");
        assertEquals(1, updatedSecond.position());
        assertEquals("READY_FOR_ADVISOR", updatedSecond.status());

        // F-29 chat history attached to client dossier
        service.recordChatMessage(11L, "conseiller-01", "client-11", "Bonjour, je souhaite simuler un credit.");
        service.recordChatMessage(11L, "conseiller-01", "conseiller-01", "Bonjour, je regarde votre dossier.");
        List<ChatMessageDto> history = service.getClientChatHistory(11L);
        assertEquals(2, history.size());
        assertEquals("client-11", history.get(0).senderUsername());
    }

    @Test
    void dashboardComputesKpisWithFiltersAndExportsValidXlsxAndPdf() throws Exception {
        em.getTransaction().begin();
        Client vip = new Client("Amina", "Tazi", "VIP00123", mad("25000.00"), FamilyStatus.MARRIED, "VIP");
        Client std = new Client("Karim", "Idrissi", "STD00456", mad("8000.00"), FamilyStatus.SINGLE, "STANDARD");
        em.persist(vip);
        em.persist(std);

        CurrentAccount accVip = new CurrentAccount(vip, "ACC-DASH-1", "RIB-DASH-1", mad("120000.00"), mad("5000.00"));
        CurrentAccount accStd = new CurrentAccount(std, "ACC-DASH-2", "RIB-DASH-2", mad("15000.00"), mad("1000.00"));
        em.persist(accVip);
        em.persist(accStd);

        AccountOperation op1 = new AccountOperation(accVip, OperationDirection.CREDIT, mad("10000.00"), "Virement salaire");
        em.persist(op1);
        em.getTransaction().commit();

        DashboardAnalyticsServiceBean service = new DashboardAnalyticsServiceBean(em);

        DashboardKpiDto allKpis = service.computeKpis(new DashboardFilter(null, null, null, null, null));
        assertEquals(new BigDecimal("135000.00"), allKpis.totalDeposits());
        assertEquals(1L, allKpis.operationCount());
        assertEquals(1L, allKpis.clientsBySegment().get("VIP"));
        assertEquals(1L, allKpis.clientsBySegment().get("STANDARD"));

        DashboardKpiDto vipOnly = service.computeKpis(new DashboardFilter(null, null, "VIP", null, null));
        assertEquals(new BigDecimal("120000.00"), vipOnly.totalDeposits());
        assertEquals(1, vipOnly.clientsBySegment().size());

        // Verify valid OpenXML .xlsx archive
        byte[] xlsx = service.exportExcelXlsx(allKpis);
        assertTrue(xlsx.length > 200);
        boolean foundSheet = false;
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(xlsx))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if ("xl/worksheets/sheet1.xml".equals(entry.getName())) {
                    foundSheet = true;
                }
            }
        }
        assertTrue(foundSheet, "XLSX must contain xl/worksheets/sheet1.xml");

        // Verify valid PDF 1.4
        byte[] pdf = service.exportPdf(allKpis);
        String header = new String(pdf, 0, Math.min(8, pdf.length), StandardCharsets.ISO_8859_1);
        assertTrue(header.startsWith("%PDF-1.4"));
    }

    private static Money mad(String amount) {
        return new Money(new BigDecimal(amount), MonetaryCurrency.MAD);
    }
}
