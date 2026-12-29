package ma.ensam.bankcore.core.application;

import jakarta.ejb.EJB;
import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Orchestrateur Timer EJB pour les virements programmés/permanents (F-09),
 * la règle RM-01 (retry toutes les 2 h pendant 24 h) et les rappels F-10.
 */
@Singleton
@Startup
public class TransferRetryScheduler {
    private static final Logger LOGGER = Logger.getLogger(TransferRetryScheduler.class.getName());

    @EJB
    private ScheduledTransferServiceBean scheduledTransferService;

    public TransferRetryScheduler() {
    }

    TransferRetryScheduler(ScheduledTransferServiceBean scheduledTransferService) {
        this.scheduledTransferService = Objects.requireNonNull(
                scheduledTransferService,
                "scheduledTransferService is required"
        );
    }

    @Schedule(second = "0", minute = "0", hour = "*/2", persistent = false)
    public void processPendingTransfers() {
        try {
            int processed = scheduledTransferService.processDueTransfers();
            LOGGER.info("Traitement planifié RM-01/F-09 terminé : " + processed + " virement(s) traité(s).");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors du traitement des virements programmés/en attente", e);
        }
    }

    @Schedule(second = "0", minute = "0", hour = "*/6", persistent = false)
    public void processUpcomingReminders() {
        try {
            int reminders = scheduledTransferService.sendUpcomingReminders();
            LOGGER.info("Rappels d'échéance F-10 envoyés : " + reminders);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de l'envoi des rappels d'échéance F-10", e);
        }
    }
}
