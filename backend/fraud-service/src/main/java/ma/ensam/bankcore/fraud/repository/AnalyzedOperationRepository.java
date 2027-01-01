package ma.ensam.bankcore.fraud.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import ma.ensam.bankcore.fraud.domain.AnalyzedOperation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalyzedOperationRepository extends JpaRepository<AnalyzedOperation, Long> {

    Optional<AnalyzedOperation> findByOperationRef(String operationRef);

    List<AnalyzedOperation> findByClientIdOrderByOccurredAtDesc(Long clientId);

    List<AnalyzedOperation> findByClientIdAndOccurredAtBetween(Long clientId, Instant from, Instant to);
}
