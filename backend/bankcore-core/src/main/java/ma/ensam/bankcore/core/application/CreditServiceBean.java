package ma.ensam.bankcore.core.application;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import ma.ensam.bankcore.core.application.credit.CreditCalculator;
import ma.ensam.bankcore.core.application.credit.CreditContractPdfGenerator;
import ma.ensam.bankcore.core.application.exception.ClientNotActiveException;
import ma.ensam.bankcore.core.application.exception.ClientNotFoundException;
import ma.ensam.bankcore.core.application.exception.CreditNotFoundException;
import ma.ensam.bankcore.core.application.exception.DebtRatioExceededException;
import ma.ensam.bankcore.core.application.exception.InvalidCreditRequestException;
import ma.ensam.bankcore.core.application.exception.InvalidCreditStateException;
import ma.ensam.bankcore.core.application.messaging.TransferEventPublisher;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.ClientStatus;
import ma.ensam.bankcore.core.domain.entity.CreditApplication;
import ma.ensam.bankcore.core.domain.entity.CreditApplicationStatus;
import ma.ensam.bankcore.core.domain.entity.CreditDecision;
import ma.ensam.bankcore.core.domain.entity.CreditValidationStage;
import ma.ensam.bankcore.core.dto.credit.AmortizationLineDto;
import ma.ensam.bankcore.core.dto.credit.CreditApplicationCreateDto;
import ma.ensam.bankcore.core.dto.credit.CreditApplicationResponseDto;
import ma.ensam.bankcore.core.dto.credit.CreditDecisionRequestDto;
import ma.ensam.bankcore.core.dto.credit.CreditDecisionResponseDto;
import ma.ensam.bankcore.core.dto.credit.CreditSimulationRequestDto;
import ma.ensam.bankcore.core.dto.credit.CreditSimulationResponseDto;
import ma.ensam.bankcore.core.dto.messaging.TransferEventDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Service métier du module 5.3 Crédits (F-11 à F-14 et RM-02) :
 * simulation, demande avec contrôle d'endettement, dérogation directeur <= 45 %
 * avec justification obligatoire et alerte analyste, circuit conseiller -> directeur -> analyste,
 * tableau d'amortissement et génération de contrat PDF.
 */
@Stateless
public class CreditServiceBean {
    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

    @EJB
    private TransferEventPublisher eventPublisher;

    private ClockProvider clock = new ClockProvider();

    public CreditServiceBean() {
    }

    CreditServiceBean(
            EntityManager entityManager,
            TransferEventPublisher eventPublisher,
            ClockProvider clock
    ) {
        this.entityManager = Objects.requireNonNull(entityManager, "entityManager is required");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "eventPublisher is required");
        this.clock = Objects.requireNonNull(clock, "clock is required");
    }

    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public CreditSimulationResponseDto simulate(CreditSimulationRequestDto request) {
        Objects.requireNonNull(request, "request is required");
        return CreditCalculator.simulate(
                request.principalAmount(),
                request.currency(),
                request.durationMonths(),
                request.annualRatePercent()
        );
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public CreditApplicationResponseDto submitApplication(CreditApplicationCreateDto request) {
        Objects.requireNonNull(request, "request is required");
        Client client = entityManager.find(Client.class, request.clientId());
        if (client == null) {
            throw new ClientNotFoundException(request.clientId());
        }
        if (client.getStatus() != ClientStatus.ACTIVE) {
            throw new ClientNotActiveException(request.clientId());
        }
        if (request.currency() != client.getMonthlyNetIncome().getCurrency()) {
            throw new InvalidCreditRequestException(
                    "Credit currency must match client's income currency ("
                            + client.getMonthlyNetIncome().getCurrency() + ")"
            );
        }

        CreditSimulationResponseDto simulation = CreditCalculator.simulate(
                request.principalAmount(),
                request.currency(),
                request.durationMonths(),
                request.annualRatePercent()
        );

        BigDecimal declaredDebt = request.existingMonthlyDebt() == null
                ? BigDecimal.ZERO.setScale(2, CreditCalculator.ROUNDING)
                : request.existingMonthlyDebt().setScale(2, CreditCalculator.ROUNDING);
        BigDecimal activeCreditInstallments = sumApprovedMonthlyInstallments(client.getId());
        BigDecimal totalExistingDebt = declaredDebt.add(activeCreditInstallments);
        BigDecimal monthlyIncome = client.getMonthlyNetIncome().getAmount();

        BigDecimal debtRatio = CreditCalculator.computeDebtRatioPercent(
                totalExistingDebt,
                simulation.monthlyInstallment(),
                monthlyIncome
        );

        CreditApplicationStatus initialStatus;
        String rejectionReason = null;
        if (debtRatio.compareTo(CreditApplication.DIRECTOR_OVERRIDE_LIMIT_PERCENT) > 0) {
            initialStatus = CreditApplicationStatus.REJECTED;
            rejectionReason = "Debt ratio " + debtRatio.toPlainString()
                    + "% exceeds the absolute 45% maximum (RM-02)";
        } else if (debtRatio.compareTo(CreditApplication.STANDARD_DEBT_LIMIT_PERCENT) > 0) {
            initialStatus = CreditApplicationStatus.BLOCKED_DEBT_RATIO;
        } else {
            initialStatus = CreditApplicationStatus.SUBMITTED;
        }

        CreditApplication application = new CreditApplication(
                client,
                simulation.principalAmount(),
                simulation.currency(),
                simulation.durationMonths(),
                simulation.annualRatePercent(),
                simulation.monthlyInstallment(),
                simulation.totalInterest(),
                simulation.totalRepayment(),
                totalExistingDebt,
                monthlyIncome,
                debtRatio,
                initialStatus,
                request.requester(),
                request.purpose(),
                rejectionReason
        );
        entityManager.persist(application);
        entityManager.flush();

        return toResponse(application);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public CreditApplicationResponseDto advisorDecision(long creditId, CreditDecisionRequestDto request) {
        Objects.requireNonNull(request, "request is required");
        CreditApplication app = findForUpdate(creditId);
        if (app.getStatus() == CreditApplicationStatus.BLOCKED_DEBT_RATIO) {
            throw new DebtRatioExceededException(
                    app.getDebtRatioPercent(),
                    "Application is blocked above 40% debt ratio; only a branch director can override up to 45%"
            );
        }
        app.requireStatus(CreditApplicationStatus.SUBMITTED);
        String actor = validateDistinctActor(app, request.actor());

        if (request.approved()) {
            app.markAdvisorApproved();
        } else {
            app.markRejected(request.comment() == null ? "Rejected by advisor" : request.comment());
        }
        recordDecision(app, CreditValidationStage.ADVISOR, actor, request.approved(), false, request.comment());
        return toResponse(app);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public CreditApplicationResponseDto directorDecision(long creditId, CreditDecisionRequestDto request) {
        Objects.requireNonNull(request, "request is required");
        CreditApplication app = findForUpdate(creditId);
        if (app.getStatus() == CreditApplicationStatus.BLOCKED_DEBT_RATIO) {
            throw new DebtRatioExceededException(
                    app.getDebtRatioPercent(),
                    "Application is blocked by RM-02; use director override with mandatory justification"
            );
        }
        app.requireStatus(CreditApplicationStatus.ADVISOR_APPROVED);
        String actor = validateDistinctActor(app, request.actor());

        if (request.approved()) {
            app.markDirectorApproved();
        } else {
            app.markRejected(request.comment() == null ? "Rejected by branch director" : request.comment());
        }
        recordDecision(app, CreditValidationStage.BRANCH_DIRECTOR, actor, request.approved(), false, request.comment());
        return toResponse(app);
    }

    /**
     * Dérogation RM-02 par le directeur d'agence :
     * autorisée uniquement si 40 % < ratio <= 45 %, avec justification obligatoire,
     * sans auto-validation, et alerte immédiate à l'analyste risque via JMS.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public CreditApplicationResponseDto directorOverride(long creditId, String director, String justification) {
        CreditApplication app = findForUpdate(creditId);
        if (app.getDebtRatioPercent().compareTo(CreditApplication.DIRECTOR_OVERRIDE_LIMIT_PERCENT) > 0) {
            throw new DebtRatioExceededException(
                    app.getDebtRatioPercent(),
                    "Debt ratio " + app.getDebtRatioPercent().toPlainString()
                            + "% exceeds 45% maximum; override is forbidden by RM-02"
            );
        }
        app.requireStatus(CreditApplicationStatus.BLOCKED_DEBT_RATIO);

        String normalizedDirector = validateDistinctActor(app, director);
        if (justification == null || justification.trim().isEmpty()) {
            throw new InvalidCreditRequestException(
                    "Mandatory justification is required for a RM-02 director override"
            );
        }

        app.applyDirectorOverride(normalizedDirector, justification.trim());
        Instant now = clock.now();
        recordDecision(
                app,
                CreditValidationStage.BRANCH_DIRECTOR,
                normalizedDirector,
                true,
                true,
                justification.trim()
        );

        if (eventPublisher != null) {
            eventPublisher.publish(new TransferEventDto(
                    "credit-" + app.getId() + "-rm02-override",
                    "corr-credit-" + app.getId(),
                    "CREDIT_DEBT_OVERRIDE_ALERT",
                    String.valueOf(app.getId()),
                    String.valueOf(app.getClient().getId()),
                    "CREDIT",
                    "RISK_ANALYST",
                    app.getPrincipalAmount(),
                    app.getCurrency().name(),
                    app.getStatus().name(),
                    "RM-02 director override (" + app.getDebtRatioPercent().toPlainString()
                            + "%) by " + normalizedDirector + ": " + justification.trim(),
                    now
            ));
        }
        return toResponse(app);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public CreditApplicationResponseDto analystDecision(long creditId, CreditDecisionRequestDto request) {
        Objects.requireNonNull(request, "request is required");
        CreditApplication app = findForUpdate(creditId);
        app.requireStatus(CreditApplicationStatus.DIRECTOR_APPROVED);
        String actor = validateDistinctActor(app, request.actor());

        if (request.approved()) {
            app.markAnalystApproved();
        } else {
            app.markRejected(request.comment() == null ? "Rejected by risk analyst" : request.comment());
        }
        recordDecision(app, CreditValidationStage.RISK_ANALYST, actor, request.approved(), false, request.comment());
        return toResponse(app);
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public CreditApplicationResponseDto get(long creditId) {
        return toResponse(findApplication(creditId));
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<CreditApplicationResponseDto> listForClient(long clientId) {
        List<CreditApplication> apps = entityManager.createQuery(
                        "SELECT c FROM CreditApplication c JOIN FETCH c.client "
                                + "WHERE c.client.id = :clientId ORDER BY c.createdAt DESC, c.id DESC",
                        CreditApplication.class
                )
                .setParameter("clientId", clientId)
                .getResultList();
        return apps.stream().map(this::toResponse).toList();
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<AmortizationLineDto> amortizationSchedule(long creditId) {
        CreditApplication app = findApplication(creditId);
        return CreditCalculator.simulate(
                app.getPrincipalAmount(),
                app.getCurrency(),
                app.getDurationMonths(),
                app.getAnnualRatePercent()
        ).amortizationSchedule();
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public byte[] generateContractPdf(long creditId) {
        CreditApplication app = findApplication(creditId);
        List<AmortizationLineDto> schedule = CreditCalculator.simulate(
                app.getPrincipalAmount(),
                app.getCurrency(),
                app.getDurationMonths(),
                app.getAnnualRatePercent()
        ).amortizationSchedule();
        return CreditContractPdfGenerator.generate(app, schedule);
    }

    private String validateDistinctActor(CreditApplication app, String actor) {
        if (actor == null || actor.trim().isEmpty() || actor.trim().length() > 80) {
            throw new InvalidCreditRequestException("Actor must be non-blank and at most 80 characters");
        }
        String normalized = actor.trim();
        if (normalized.equalsIgnoreCase(app.getRequester().trim())) {
            throw new InvalidCreditRequestException("Requester cannot validate or override their own credit application");
        }
        List<String> previousActors = entityManager.createQuery(
                        "SELECT d.actor FROM CreditDecision d WHERE d.application.id = :appId",
                        String.class
                )
                .setParameter("appId", app.getId())
                .getResultList();
        String lower = normalized.toLowerCase(Locale.ROOT);
        for (String prev : previousActors) {
            if (prev.trim().toLowerCase(Locale.ROOT).equals(lower)) {
                throw new InvalidCreditRequestException("The same actor cannot validate multiple stages of a credit application");
            }
        }
        return normalized;
    }

    private void recordDecision(
            CreditApplication app,
            CreditValidationStage stage,
            String actor,
            boolean approved,
            boolean overrideUsed,
            String comment
    ) {
        entityManager.persist(new CreditDecision(
                app,
                stage,
                actor,
                approved,
                overrideUsed,
                comment,
                clock.now()
        ));
        entityManager.flush();
    }

    private BigDecimal sumApprovedMonthlyInstallments(long clientId) {
        BigDecimal total = entityManager.createQuery(
                        "SELECT COALESCE(SUM(c.monthlyInstallment), 0) FROM CreditApplication c "
                                + "WHERE c.client.id = :clientId AND c.status = :approved",
                        BigDecimal.class
                )
                .setParameter("clientId", clientId)
                .setParameter("approved", CreditApplicationStatus.APPROVED)
                .getSingleResult();
        return total == null ? BigDecimal.ZERO : total;
    }

    private CreditApplication findForUpdate(long creditId) {
        CreditApplication app = entityManager.find(CreditApplication.class, creditId, LockModeType.PESSIMISTIC_WRITE);
        if (app == null) {
            throw new CreditNotFoundException(creditId);
        }
        return app;
    }

    private CreditApplication findApplication(long creditId) {
        List<CreditApplication> list = entityManager.createQuery(
                        "SELECT c FROM CreditApplication c JOIN FETCH c.client WHERE c.id = :id",
                        CreditApplication.class
                )
                .setParameter("id", creditId)
                .getResultList();
        if (list.isEmpty()) {
            throw new CreditNotFoundException(creditId);
        }
        return list.get(0);
    }

    private CreditApplicationResponseDto toResponse(CreditApplication app) {
        List<CreditDecisionResponseDto> decisions = app.getId() == null
                ? List.of()
                : entityManager.createQuery(
                                "SELECT d FROM CreditDecision d WHERE d.application.id = :appId ORDER BY d.decidedAt ASC, d.id ASC",
                                CreditDecision.class
                        )
                        .setParameter("appId", app.getId())
                        .getResultList()
                        .stream()
                        .map(CreditDecisionResponseDto::from)
                        .toList();
        return CreditApplicationResponseDto.from(app, decisions);
    }
}
