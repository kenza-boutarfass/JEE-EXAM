package ma.ensam.bankcore.core.application;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import ma.ensam.bankcore.core.application.exception.ClientNotFoundException;
import ma.ensam.bankcore.core.application.exception.DuplicateClientCinException;
import ma.ensam.bankcore.core.application.exception.InvalidClientSearchException;
import ma.ensam.bankcore.core.domain.entity.BankAccount;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.ClientPortfolioAssignment;
import ma.ensam.bankcore.core.dto.client.ClientRequestDto;
import ma.ensam.bankcore.core.dto.client.ClientResponseDto;
import ma.ensam.bankcore.core.dto.client.ClientSearchPageDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Stateless
public class ClientServiceBean {
    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

    public ClientServiceBean() {
    }

    ClientServiceBean(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public Client create(ClientRequestDto request) {
        Client client = request.toEntity();
        if (cinExists(client.getCin(), null)) {
            throw new DuplicateClientCinException();
        }

        entityManager.persist(client);
        entityManager.flush();
        return client;
    }

    public Client findById(long id) {
        Client client = entityManager.find(Client.class, id);
        if (client == null) {
            throw new ClientNotFoundException(id);
        }
        return client;
    }

    public Client update(long id, ClientRequestDto request) {
        Client client = findById(id);
        Client requestedProfile = request.toEntity();
        if (cinExists(requestedProfile.getCin(), id)) {
            throw new DuplicateClientCinException();
        }
        request.update(client);
        return client;
    }

    public void close(long id) {
        findById(id).close();
    }

    public ClientSearchPageDto search(
            String name,
            String cin,
            String accountNumber,
            String segment,
            int page,
            int size
    ) {
        return search(name, cin, accountNumber, segment, null, page, size);
    }

    public ClientSearchPageDto search(
            String name,
            String cin,
            String accountNumber,
            String segment,
            String advisor,
            int page,
            int size
    ) {
        if (page < 0 || size < 1 || size > 100 || page > Integer.MAX_VALUE / size) {
            throw new InvalidClientSearchException("Page must be non-negative and size must be between 1 and 100");
        }

        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Client> query = criteriaBuilder.createQuery(Client.class);
        Root<Client> client = query.from(Client.class);
        query.select(client)
                .distinct(true)
                .where(filters(criteriaBuilder, query, client, name, cin, accountNumber, segment, advisor))
                .orderBy(
                        criteriaBuilder.asc(client.<String>get("lastName")),
                        criteriaBuilder.asc(client.<String>get("firstName")),
                        criteriaBuilder.asc(client.get("id"))
                );
        List<ClientResponseDto> results = entityManager.createQuery(query)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList()
                .stream()
                .map(ClientResponseDto::from)
                .toList();

        CriteriaQuery<Long> countQuery = criteriaBuilder.createQuery(Long.class);
        Root<Client> countRoot = countQuery.from(Client.class);
        countQuery.select(criteriaBuilder.countDistinct(countRoot.get("id")))
                .where(filters(criteriaBuilder, countQuery, countRoot, name, cin, accountNumber, segment, advisor));
        long totalElements = entityManager.createQuery(countQuery).getSingleResult();

        return new ClientSearchPageDto(results, page, size, totalElements);
    }

    private boolean cinExists(String cin, Long excludedClientId) {
        List<Client> matches = entityManager.createNamedQuery("Client.findByCin", Client.class)
                .setParameter("cin", cin)
                .setMaxResults(1)
                .getResultList();
        return matches.stream().anyMatch(match -> !match.getId().equals(excludedClientId));
    }

    private static Predicate[] filters(
            CriteriaBuilder criteriaBuilder,
            CriteriaQuery<?> parentQuery,
            Root<Client> client,
            String name,
            String cin,
            String accountNumber,
            String segment,
            String advisor
    ) {
        List<Predicate> predicates = new ArrayList<>();
        String normalizedName = normalize(name);
        if (normalizedName != null) {
            for (String token : normalizedName.split("\\s+")) {
                String pattern = containsPattern(token);
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(client.<String>get("firstName")),
                                pattern,
                                '\\'
                        ),
                        criteriaBuilder.like(
                                criteriaBuilder.lower(client.<String>get("lastName")),
                                pattern,
                                '\\'
                        )
                ));
            }
        }

        addContainsFilter(
                predicates,
                criteriaBuilder,
                client.<String>get("cin"),
                cin
        );
        addContainsFilter(
                predicates,
                criteriaBuilder,
                client.<String>get("segment"),
                segment
        );

        String normalizedAccountNumber = normalize(accountNumber);
        if (normalizedAccountNumber != null) {
            Join<Client, BankAccount> account = client.join("accounts", JoinType.INNER);
            predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(account.<String>get("accountNumber")),
                    containsPattern(normalizedAccountNumber),
                    '\\'
            ));
        }

        String normalizedAdvisor = normalize(advisor);
        if (normalizedAdvisor != null) {
            Subquery<Long> advisorSubquery = parentQuery.subquery(Long.class);
            Root<ClientPortfolioAssignment> assignment = advisorSubquery.from(ClientPortfolioAssignment.class);
            advisorSubquery.select(assignment.get("clientId"))
                    .where(criteriaBuilder.like(
                            criteriaBuilder.lower(assignment.<String>get("advisorUsername")),
                            containsPattern(normalizedAdvisor),
                            '\\'
                    ));
            predicates.add(client.get("id").in(advisorSubquery));
        }
        return predicates.toArray(new Predicate[0]);
    }

    private static void addContainsFilter(
            List<Predicate> predicates,
            CriteriaBuilder criteriaBuilder,
            jakarta.persistence.criteria.Expression<String> field,
            String value
    ) {
        String normalizedValue = normalize(value);
        if (normalizedValue != null) {
            predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(field),
                    containsPattern(normalizedValue),
                    '\\'
            ));
        }
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private static String containsPattern(String value) {
        String escaped = value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
