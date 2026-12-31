package ma.ensam.bankcore.core.application;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.bankcore.core.application.exception.AccessDeniedException;
import ma.ensam.bankcore.core.application.exception.ClientNotFoundException;
import ma.ensam.bankcore.core.application.exception.InvalidAdminRequestException;
import ma.ensam.bankcore.core.domain.entity.AdvisorDelegation;
import ma.ensam.bankcore.core.domain.entity.Agency;
import ma.ensam.bankcore.core.domain.entity.BankProduct;
import ma.ensam.bankcore.core.domain.entity.BankProductType;
import ma.ensam.bankcore.core.domain.entity.BankRole;
import ma.ensam.bankcore.core.domain.entity.BankUser;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.ClientPortfolioAssignment;
import ma.ensam.bankcore.core.dto.account.BankAccountResponseDto;
import ma.ensam.bankcore.core.dto.admin.AccountantAccountViewDto;
import ma.ensam.bankcore.core.dto.admin.DelegationCreateDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Administration (F-33), délégations entre conseillers 1–30 jours (F-35),
 * contrôle d'accès par portefeuille/propriété (S-07), filtrage comptable (S-08)
 * et traçabilité RM-08 sur toutes les actions sensibles.
 */
@Stateless
public class AdminServiceBean {
    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

    @EJB
    private AuditServiceBean auditService;

    private ClockProvider clock = new ClockProvider();

    public AdminServiceBean() {
    }

    AdminServiceBean(EntityManager entityManager, AuditServiceBean auditService, ClockProvider clock) {
        this.entityManager = Objects.requireNonNull(entityManager, "entityManager is required");
        this.auditService = Objects.requireNonNull(auditService, "auditService is required");
        this.clock = Objects.requireNonNull(clock, "clock is required");
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Agency createAgency(String code, String name, String city, String actor, String ip) {
        Agency agency = new Agency(code, name, city);
        entityManager.persist(agency);
        entityManager.flush();
        auditService.record(actor, BankRole.ADMIN.name(), "AGENCY_CREATE", "AGENCY",
                String.valueOf(agency.getId()), ip, "Created agency " + agency.getCode());
        return agency;
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Agency> listAgencies() {
        return entityManager.createQuery("SELECT a FROM Agency a ORDER BY a.code ASC", Agency.class)
                .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public BankProduct createProduct(
            String code,
            String name,
            BankProductType type,
            BigDecimal baseRatePercent,
            String actor,
            String ip
    ) {
        BankProduct product = new BankProduct(code, name, type, baseRatePercent);
        entityManager.persist(product);
        entityManager.flush();
        auditService.record(actor, BankRole.ADMIN.name(), "PRODUCT_CREATE", "BANK_PRODUCT",
                String.valueOf(product.getId()), ip, "Created product " + product.getCode());
        return product;
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<BankProduct> listProducts() {
        return entityManager.createQuery("SELECT p FROM BankProduct p ORDER BY p.code ASC", BankProduct.class)
                .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public BankUser createUser(
            String username,
            String fullName,
            String email,
            BankRole role,
            Long agencyId,
            String actor,
            String ip
    ) {
        Agency agency = agencyId == null ? null : entityManager.find(Agency.class, agencyId);
        if (agencyId != null && agency == null) {
            throw new InvalidAdminRequestException("Agency " + agencyId + " was not found");
        }
        BankUser user = new BankUser(username, fullName, email, role, agency);
        entityManager.persist(user);
        entityManager.flush();
        auditService.record(actor, BankRole.ADMIN.name(), "USER_CREATE", "BANK_USER",
                String.valueOf(user.getId()), ip, "Created user " + user.getUsername() + " role=" + role);
        return user;
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<BankUser> listUsers() {
        return entityManager.createQuery("SELECT u FROM BankUser u ORDER BY u.username ASC", BankUser.class)
                .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void assignClientToAdvisor(long clientId, String advisorUsername, String actor, String ip) {
        Client client = entityManager.find(Client.class, clientId);
        if (client == null) {
            throw new ClientNotFoundException(clientId);
        }
        Instant now = clock.now();
        ClientPortfolioAssignment existing = entityManager.find(ClientPortfolioAssignment.class, clientId);
        if (existing == null) {
            entityManager.persist(new ClientPortfolioAssignment(client, advisorUsername, now));
        } else {
            existing.reassign(advisorUsername, now);
        }
        entityManager.flush();
        auditService.record(actor, BankRole.ADMIN.name(), "PORTFOLIO_ASSIGN", "CLIENT",
                String.valueOf(clientId), ip, "Assigned to advisor " + advisorUsername);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public DelegationCreateDto.Response createDelegation(
            DelegationCreateDto request,
            String actor,
            BankRole actorRole,
            String ip
    ) {
        Objects.requireNonNull(request, "request is required");
        AdvisorDelegation delegation = new AdvisorDelegation(
                request.fromAdvisor(),
                request.toAdvisor(),
                request.startsAt(),
                request.endsAt(),
                request.reason(),
                actor,
                clock.now()
        );
        entityManager.persist(delegation);
        entityManager.flush();
        auditService.record(
                actor,
                actorRole.name(),
                "DELEGATION_CREATE",
                "ADVISOR_DELEGATION",
                String.valueOf(delegation.getId()),
                ip,
                delegation.getFromAdvisor() + " -> " + delegation.getToAdvisor()
                        + " [" + delegation.getStartsAt() + " .. " + delegation.getEndsAt() + "]"
        );
        return DelegationCreateDto.Response.from(delegation);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public DelegationCreateDto.Response revokeDelegation(
            long delegationId,
            String actor,
            BankRole actorRole,
            String ip
    ) {
        AdvisorDelegation delegation = entityManager.find(AdvisorDelegation.class, delegationId);
        if (delegation == null) {
            throw new InvalidAdminRequestException("Delegation " + delegationId + " was not found");
        }
        delegation.revoke();
        entityManager.flush();
        auditService.record(
                actor,
                actorRole.name(),
                "DELEGATION_REVOKE",
                "ADVISOR_DELEGATION",
                String.valueOf(delegationId),
                ip,
                "Revoked delegation " + delegation.getFromAdvisor() + " -> " + delegation.getToAdvisor()
        );
        return DelegationCreateDto.Response.from(delegation);
    }

    /**
     * Contrôle d'accès par portefeuille/propriété et délégation active (S-07, F-35).
     * Toute lecture autorisée est auditée ; tout accès interdit renvoie {@link AccessDeniedException} (403)
     * et est systématiquement journalisé dans le journal append-only RM-08.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void assertAccountOrClientAccess(
            long clientId,
            String entityType,
            String entityId,
            String action,
            String actor,
            BankRole role,
            String ip
    ) {
        Client client = entityManager.find(Client.class, clientId);
        if (client == null) {
            throw new ClientNotFoundException(clientId);
        }
        boolean allowed = switch (role) {
            case ADMIN -> !isClientOperationAccess(entityType, action);
            case DIRECTEUR_AGENCE, ANALYSTE_RISQUE, CAISSIER, COMPTABLE -> true;
            case CLIENT -> actor != null && actor.trim().equalsIgnoreCase(client.getCin());
            case CONSEILLER -> isAdvisorAuthorizedForClient(clientId, actor, clock.now());
        };

        if (!allowed) {
            auditService.record(
                    actor,
                    role.name(),
                    "ACCESS_DENIED_" + action,
                    entityType,
                    entityId,
                    ip,
                    "Forbidden access to client #" + clientId
            );
            throw new AccessDeniedException(
                    "Access denied for " + role + " (" + actor + ") on " + entityType + " #" + entityId
            );
        }

        auditService.record(
                actor,
                role.name(),
                action,
                entityType,
                entityId,
                ip,
                "Authorized access for client #" + clientId
        );
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void assignProductToAgency(long agencyId, long productId, String actor, String ip) {
        Agency agency = entityManager.find(Agency.class, agencyId);
        if (agency == null) {
            throw new InvalidAdminRequestException("Agency " + agencyId + " was not found");
        }
        BankProduct product = entityManager.find(BankProduct.class, productId);
        if (product == null) {
            throw new InvalidAdminRequestException("Bank product " + productId + " was not found");
        }
        agency.offerProduct(product);
        entityManager.flush();
        auditService.record(actor, BankRole.ADMIN.name(), "AGENCY_PRODUCT_LINK", "AGENCY",
                String.valueOf(agencyId), ip, "Linked product " + product.getCode() + " to agency " + agency.getCode());
    }

    /**
     * Filtrage des champs par rôle (S-08) : le rôle COMPTABLE ne reçoit aucune identité client.
     */
    public Object filterAccountForRole(BankAccountResponseDto account, BankRole role) {
        if (role == BankRole.COMPTABLE) {
            return AccountantAccountViewDto.from(account);
        }
        return account;
    }

    private static boolean isClientOperationAccess(String entityType, String action) {
        boolean opEntity = entityType != null && entityType.toUpperCase().contains("OPERATION");
        boolean opAction = action != null && action.toUpperCase().contains("OPERATION");
        return opEntity || opAction;
    }

    private boolean isAdvisorAuthorizedForClient(long clientId, String advisorUsername, Instant now) {
        if (advisorUsername == null || advisorUsername.isBlank()) {
            return false;
        }
        ClientPortfolioAssignment assignment = entityManager.find(ClientPortfolioAssignment.class, clientId);
        if (assignment == null) {
            return false;
        }
        String normalizedAdvisor = advisorUsername.trim();
        if (assignment.getAdvisorUsername().equalsIgnoreCase(normalizedAdvisor)) {
            return true;
        }
        Long activeDelegations = entityManager.createQuery(
                        "SELECT COUNT(d) FROM AdvisorDelegation d "
                                + "WHERE LOWER(d.fromAdvisor) = LOWER(:owner) "
                                + "AND LOWER(d.toAdvisor) = LOWER(:delegate) "
                                + "AND d.revoked = false "
                                + "AND d.startsAt <= :now AND d.endsAt > :now",
                        Long.class
                )
                .setParameter("owner", assignment.getAdvisorUsername())
                .setParameter("delegate", normalizedAdvisor)
                .setParameter("now", now)
                .getSingleResult();
        return activeDelegations != null && activeDelegations > 0;
    }
}
