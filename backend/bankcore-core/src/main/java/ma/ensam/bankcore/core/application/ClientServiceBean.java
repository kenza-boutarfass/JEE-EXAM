package ma.ensam.bankcore.core.application;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.bankcore.core.application.exception.ClientNotFoundException;
import ma.ensam.bankcore.core.application.exception.DuplicateClientCinException;
import ma.ensam.bankcore.core.domain.entity.Client;
import ma.ensam.bankcore.core.dto.client.ClientRequestDto;

import java.util.List;

@Stateless
public class ClientServiceBean {
    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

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

    private boolean cinExists(String cin, Long excludedClientId) {
        List<Client> matches = entityManager.createNamedQuery("Client.findByCin", Client.class)
                .setParameter("cin", cin)
                .setMaxResults(1)
                .getResultList();
        return matches.stream().anyMatch(match -> !match.getId().equals(excludedClientId));
    }
}
