package ma.ensam.bankcore.core.application;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import ma.ensam.bankcore.core.application.exception.AccessDeniedException;
import ma.ensam.bankcore.core.application.exception.AuditImmutableException;
import ma.ensam.bankcore.core.application.exception.InvalidAdminRequestException;
import ma.ensam.bankcore.core.domain.entity.Agency;
import ma.ensam.bankcore.core.domain.entity.AuditLog;
import ma.ensam.bankcore.core.domain.entity.BankProduct;
import ma.ensam.bankcore.core.domain.entity.BankProductType;
import ma.ensam.bankcore.core.domain.entity.BankRole;
import ma.ensam.bankcore.core.domain.entity.BankUser;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.FamilyStatus;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.dto.account.AccountOpeningRequestDto;
import ma.ensam.bankcore.core.dto.account.BankAccountResponseDto;
import ma.ensam.bankcore.core.dto.account.BankAccountType;
import ma.ensam.bankcore.core.dto.admin.AccountantAccountViewDto;
import ma.ensam.bankcore.core.dto.admin.AuditLogResponseDto;
import ma.ensam.bankcore.core.dto.admin.DelegationCreateDto;
import ma.ensam.bankcore.core.support.MutableClock;
import ma.ensam.bankcore.core.support.TestMigrations;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests RM-08, F-33 à F-35, S-07 et S-08 :
 * - journal d'audit append-only impossible à modifier/supprimer même par ADMIN,
 * - export CSV de l'audit (qui, quoi, quand, IP),
 * - portefeuille et délégation temporaire 1 à 30 jours auditée,
 * - refus 403 journalisé sur accès hors portefeuille / autre client,
 * - filtrage comptable sans identité client et administration agences/produits/utilisateurs.
 */
class RM08Test {
    private static final String JDBC_URL =
            "jdbc:h2:mem:rm08-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL";
    private static final Instant START = Instant.parse("2026-07-01T10:00:00Z");

    private static EntityManagerFactory entityManagerFactory;
    private MutableClock clock;
    private EntityManager entityManager;
    private AuditServiceBean auditService;
    private AdminServiceBean adminService;
    private AccountServiceBean accountService;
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
        ClockProvider clockProvider = new ClockProvider(clock);
        auditService = new AuditServiceBean(entityManager, clockProvider);
        adminService = new AdminServiceBean(entityManager, auditService, clockProvider);
        accountService = new AccountServiceBean(entityManager);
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
    void auditLogIsAppendOnlyAndCannotBeModifiedOrDeletedEvenByAdmin() {
        AuditLogResponseDto entry = auditService.record(
                "conseiller-1",
                BankRole.CONSEILLER.name(),
                "ACCOUNT_READ",
                "BANK_ACCOUNT",
                "42",
                "192.168.10.15",
                "Consultation du solde"
        );

        // Même ADMIN ne peut ni modifier ni supprimer une entrée d'audit
        assertThrows(AuditImmutableException.class, () ->
                auditService.attemptModify(entry.id(), "super-admin", BankRole.ADMIN.name(), "10.0.0.1")
        );
        assertThrows(AuditImmutableException.class, () ->
                auditService.attemptDelete(entry.id(), "super-admin", BankRole.ADMIN.name(), "10.0.0.1")
        );

        // Protection JPA @PreRemove directe
        AuditLog managed = entityManager.find(AuditLog.class, entry.id());
        assertThrows(AuditImmutableException.class, () -> {
            entityManager.remove(managed);
            entityManager.flush();
        });

        // Les tentatives de falsification ont elles-mêmes été journalisées
        List<AuditLogResponseDto> logs = auditService.search(null, "AUDIT_LOG", null, null);
        assertTrue(logs.stream().anyMatch(l -> "AUDIT_TAMPER_UPDATE_BLOCKED".equals(l.action())));
        assertTrue(logs.stream().anyMatch(l -> "AUDIT_TAMPER_DELETE_BLOCKED".equals(l.action())));

        // Export CSV F-34 contient qui, quoi, quand, IP
        String csv = auditService.exportCsv("conseiller-1", "BANK_ACCOUNT", null, null);
        assertTrue(csv.contains("conseiller-1"));
        assertTrue(csv.contains("ACCOUNT_READ"));
        assertTrue(csv.contains("192.168.10.15"));
    }

    @Test
    void portfolioOwnershipAndDelegationOneToThirtyDaysAreEnforcedAndAudited() {
        Client client = createClient("CIN-PORT-1");
        adminService.assignClientToAdvisor(client.getId(), "conseiller-A", "admin-1", "10.0.0.2");

        // Conseiller titulaire autorisé et audité
        adminService.assertAccountOrClientAccess(
                client.getId(), "BANK_ACCOUNT", "101", "ACCOUNT_READ",
                "conseiller-A", BankRole.CONSEILLER, "10.0.1.10"
        );

        // Conseiller hors portefeuille refusé (403) et journalisé
        assertThrows(AccessDeniedException.class, () -> adminService.assertAccountOrClientAccess(
                client.getId(), "BANK_ACCOUNT", "101", "ACCOUNT_READ",
                "conseiller-B", BankRole.CONSEILLER, "10.0.1.20"
        ));
        assertTrue(auditService.search("conseiller-B", "BANK_ACCOUNT", null, null)
                .stream().anyMatch(l -> "ACCESS_DENIED_ACCOUNT_READ".equals(l.action())));

        // Durées invalides refusées (< 1 jour, > 30 jours, auto-délégation)
        assertThrows(InvalidAdminRequestException.class, () -> adminService.createDelegation(
                new DelegationCreateDto("conseiller-A", "conseiller-B", START, START.plus(Duration.ofHours(12)), "Trop court"),
                "directeur-1", BankRole.DIRECTEUR_AGENCE, "10.0.0.5"
        ));
        assertThrows(InvalidAdminRequestException.class, () -> adminService.createDelegation(
                new DelegationCreateDto("conseiller-A", "conseiller-B", START, START.plus(Duration.ofDays(31)), "Trop long"),
                "directeur-1", BankRole.DIRECTEUR_AGENCE, "10.0.0.5"
        ));
        assertThrows(InvalidAdminRequestException.class, () -> adminService.createDelegation(
                new DelegationCreateDto("conseiller-A", "conseiller-A", START, START.plus(Duration.ofDays(5)), "Auto"),
                "directeur-1", BankRole.DIRECTEUR_AGENCE, "10.0.0.5"
        ));

        // Délégation valide de 10 jours -> conseiller-B accède au portefeuille et c'est audité
        DelegationCreateDto.Response delegation = adminService.createDelegation(
                new DelegationCreateDto("conseiller-A", "conseiller-B", START, START.plus(Duration.ofDays(10)), "Congé annuel"),
                "directeur-1", BankRole.DIRECTEUR_AGENCE, "10.0.0.5"
        );
        assertEquals("conseiller-B", delegation.toAdvisor());
        assertTrue(auditService.search("directeur-1", "ADVISOR_DELEGATION", null, null)
                .stream().anyMatch(l -> "DELEGATION_CREATE".equals(l.action())));

        adminService.assertAccountOrClientAccess(
                client.getId(), "BANK_ACCOUNT", "101", "ACCOUNT_READ",
                "conseiller-B", BankRole.CONSEILLER, "10.0.1.20"
        );

        // Après expiration de la délégation (+11 jours) -> accès de nouveau refusé
        clock.advance(Duration.ofDays(11));
        assertThrows(AccessDeniedException.class, () -> adminService.assertAccountOrClientAccess(
                client.getId(), "BANK_ACCOUNT", "101", "ACCOUNT_READ",
                "conseiller-B", BankRole.CONSEILLER, "10.0.1.20"
        ));
    }

    @Test
    void adminCatalogSevenRolesClientOwnershipAndAccountantAnonymizationWork() {
        Agency agency = adminService.createAgency("AG-MKN", "Agence Meknès Centre", "Meknès", "admin-1", "10.0.0.1");
        BankProduct product = adminService.createProduct(
                "CRED-IMMO", "Crédit Immobilier", BankProductType.CREDIT, new BigDecimal("4.5000"), "admin-1", "10.0.0.1"
        );
        BankUser comptable = adminService.createUser(
                "comptable-1", "Nadia Benali", "nadia@bankcore.local", BankRole.COMPTABLE, agency.getId(), "admin-1", "10.0.0.1"
        );
        assertEquals(BankRole.COMPTABLE, comptable.getRole());
        assertEquals("CRED-IMMO", product.getCode());

        Client owner = createClient("CIN-OWN-1");
        Client other = createClient("CIN-OTH-2");

        // CLIENT ne peut accéder qu'à ses propres comptes
        adminService.assertAccountOrClientAccess(
                owner.getId(), "BANK_ACCOUNT", "200", "ACCOUNT_READ",
                "CIN-OWN-1", BankRole.CLIENT, "172.16.0.9"
        );
        assertThrows(AccessDeniedException.class, () -> adminService.assertAccountOrClientAccess(
                other.getId(), "BANK_ACCOUNT", "201", "ACCOUNT_READ",
                "CIN-OWN-1", BankRole.CLIENT, "172.16.0.9"
        ));

        // Filtrage S-08 : le comptable reçoit une vue sans identité nominative client
        BankAccountResponseDto account = accountService.openAccount(
                owner.getId(),
                new AccountOpeningRequestDto(
                        BankAccountType.CURRENT,
                        MonetaryCurrency.MAD,
                        new BigDecimal("5000.00"),
                        BigDecimal.ZERO
                )
        );
        Object filteredForAccountant = adminService.filterAccountForRole(account, BankRole.COMPTABLE);
        AccountantAccountViewDto view = assertInstanceOf(AccountantAccountViewDto.class, filteredForAccountant);
        assertEquals(account.accountNumber(), view.accountNumber());
        assertEquals(new BigDecimal("5000.00"), view.balance());

        // Lot 1 (p. 4) : ADMIN interdit de lire les opérations d'un client (403 journalisé)
        assertThrows(AccessDeniedException.class, () -> adminService.assertAccountOrClientAccess(
                owner.getId(), "ACCOUNT_OPERATION", String.valueOf(account.id()), "OPERATION_LIST_READ",
                "admin-1", BankRole.ADMIN, "10.0.0.1"
        ));

        // Lot 1 (p. 4) : CAISSIER dépôts et retraits en agence
        BankAccountResponseDto afterDeposit = accountService.deposit(
                account.id(), new Money(new BigDecimal("1500.00"), MonetaryCurrency.MAD), "Dépôt guichet"
        );
        assertEquals(new BigDecimal("6500.00"), afterDeposit.balance().amount());
        BankAccountResponseDto afterWithdraw = accountService.withdraw(
                account.id(), new Money(new BigDecimal("500.00"), MonetaryCurrency.MAD), "Retrait guichet"
        );
        assertEquals(new BigDecimal("6000.00"), afterWithdraw.balance().amount());

        // Lot 1 (p. 9) : Relation JPA @ManyToMany Agency <-> BankProduct
        adminService.assignProductToAgency(agency.getId(), product.getId(), "admin-1", "10.0.0.1");
        entityManager.refresh(agency);
        assertEquals(1, agency.getOfferedProducts().size());
        assertTrue(agency.getOfferedProducts().stream().anyMatch(p -> "CRED-IMMO".equals(p.getCode())));
    }

    private Client createClient(String cin) {
        sequence++;
        Client client = new Client(
                "Kenza",
                "Tazi-" + sequence,
                cin,
                new Money(new BigDecimal("12000.00"), MonetaryCurrency.MAD),
                FamilyStatus.SINGLE,
                "STANDARD"
        );
        entityManager.persist(client);
        entityManager.flush();
        return client;
    }
}
