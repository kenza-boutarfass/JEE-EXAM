package ma.ensam.bankcore.core.application;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.bankcore.core.application.exception.BeneficiaryNotFoundException;
import ma.ensam.bankcore.core.application.exception.ClientNotActiveException;
import ma.ensam.bankcore.core.application.exception.ClientNotFoundException;
import ma.ensam.bankcore.core.application.exception.DuplicateBeneficiaryException;
import ma.ensam.bankcore.core.domain.entity.Beneficiary;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.domain.entity.ClientStatus;
import ma.ensam.bankcore.core.dto.beneficiary.BeneficiaryRequestDto;
import ma.ensam.bankcore.core.dto.beneficiary.BeneficiaryResponseDto;

import java.util.List;

@Stateless
public class BeneficiaryServiceBean {
    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

    public BeneficiaryServiceBean() {
    }

    BeneficiaryServiceBean(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public BeneficiaryResponseDto create(long clientId, BeneficiaryRequestDto request) {
        Client client = entityManager.find(Client.class, clientId);
        if (client == null) {
            throw new ClientNotFoundException(clientId);
        }
        if (client.getStatus() != ClientStatus.ACTIVE) {
            throw new ClientNotActiveException(clientId);
        }

        Beneficiary beneficiary = new Beneficiary(
                client,
                request.name(),
                request.bankName(),
                request.accountNumber()
        );
        boolean exists = !entityManager.createQuery(
                        "SELECT b FROM Beneficiary b WHERE b.client.id = :clientId "
                                + "AND b.accountNumber = :accountNumber",
                        Beneficiary.class
                )
                .setParameter("clientId", clientId)
                .setParameter("accountNumber", beneficiary.getAccountNumber())
                .setMaxResults(1)
                .getResultList()
                .isEmpty();
        if (exists) {
            throw new DuplicateBeneficiaryException();
        }

        entityManager.persist(beneficiary);
        entityManager.flush();
        return BeneficiaryResponseDto.from(beneficiary);
    }

    public List<BeneficiaryResponseDto> findByClientId(long clientId) {
        if (entityManager.find(Client.class, clientId) == null) {
            throw new ClientNotFoundException(clientId);
        }
        return entityManager.createQuery(
                        "SELECT b FROM Beneficiary b WHERE b.client.id = :clientId ORDER BY b.createdAt DESC, b.id DESC",
                        Beneficiary.class
                )
                .setParameter("clientId", clientId)
                .getResultList()
                .stream()
                .map(BeneficiaryResponseDto::from)
                .toList();
    }

    public BeneficiaryResponseDto findByClientIdAndId(long clientId, long beneficiaryId) {
        if (entityManager.find(Client.class, clientId) == null) {
            throw new ClientNotFoundException(clientId);
        }
        List<Beneficiary> matches = entityManager.createQuery(
                        "SELECT b FROM Beneficiary b WHERE b.id = :beneficiaryId AND b.client.id = :clientId",
                        Beneficiary.class
                )
                .setParameter("beneficiaryId", beneficiaryId)
                .setParameter("clientId", clientId)
                .setMaxResults(1)
                .getResultList();
        if (matches.isEmpty()) {
            throw new BeneficiaryNotFoundException(beneficiaryId);
        }
        return BeneficiaryResponseDto.from(matches.get(0));
    }
}
