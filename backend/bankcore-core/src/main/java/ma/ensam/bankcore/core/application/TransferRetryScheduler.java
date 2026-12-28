package ma.ensam.bankcore.core.application;

import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.bankcore.core.domain.entity.TransferDraft;
import ma.ensam.bankcore.core.domain.entity.TransferStatus;
import jakarta.jms.JMSContext;
import jakarta.jms.Queue;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.logging.Logger;

@Singleton
@Startup
public class TransferRetryScheduler {

    private static final Logger LOGGER = Logger.getLogger(TransferRetryScheduler.class.getName());

    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

    @Inject
    private JMSContext jmsContext;

    @Resource(mappedName = "java:/jms/queue/TransferQueue")
    private Queue transferQueue;

    @Inject
    private TransferServiceBean transferService;

    // Toutes les 2 heures
    @Schedule(second = "0", minute = "0", hour = "*/2", persistent = false)
    public void processPendingTransfers() {
        LOGGER.info("Démarrage du traitement des virements en attente...");
        List<TransferDraft> pending = entityManager.createQuery(
                "SELECT d FROM TransferDraft d WHERE d.status = :status", TransferDraft.class)
                .setParameter("status", TransferStatus.INSUFFICIENT_FUNDS)
                .getResultList();

        for (TransferDraft draft : pending) {
            try {
                transferService.executeTransferRetry(draft.getId());
                LOGGER.info("Virement réexécuté avec succès : " + draft.getId());
            } catch (Exception e) {
                LOGGER.warning("Échec de réexécution du virement : " + draft.getId());
            }
        }
    }
}
