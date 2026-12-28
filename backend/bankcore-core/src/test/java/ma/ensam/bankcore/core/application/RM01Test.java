package ma.ensam.bankcore.core.application;

import ma.ensam.bankcore.core.domain.entity.TransferDraft;
import ma.ensam.bankcore.core.domain.entity.TransferStatus;
import ma.ensam.bankcore.core.domain.value.Money;
import ma.ensam.bankcore.core.domain.value.MonetaryCurrency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class RM01Test {

    @Mock
    private EntityManager entityManager;

    @Mock
    private TransferServiceBean transferService;

    @InjectMocks
    private TransferRetryScheduler scheduler;

    @Test
    public void testProcessPendingTransfers_findsAndRetries() {
        // GIVEN
        TransferDraft draft = mock(TransferDraft.class);
        when(draft.getId()).thenReturn(1L);
        
        TypedQuery<TransferDraft> query = mock(TypedQuery.class);
        when(entityManager.createQuery(anyString(), eq(TransferDraft.class))).thenReturn(query);
        when(query.setParameter("status", TransferStatus.INSUFFICIENT_FUNDS)).thenReturn(query);
        when(query.getResultList()).thenReturn(Collections.singletonList(draft));

        // WHEN
        scheduler.processPendingTransfers();

        // THEN
        verify(transferService).executeTransferRetry(1L);
    }
}
