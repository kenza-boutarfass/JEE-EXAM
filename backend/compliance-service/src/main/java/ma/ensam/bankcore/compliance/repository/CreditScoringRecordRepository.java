package ma.ensam.bankcore.compliance.repository;

import java.util.List;
import java.util.Optional;
import ma.ensam.bankcore.compliance.domain.CreditScoringRecord;
import ma.ensam.bankcore.compliance.domain.ScoringStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditScoringRecordRepository extends JpaRepository<CreditScoringRecord, Long> {

    Optional<CreditScoringRecord> findByCreditRequestRef(String creditRequestRef);

    List<CreditScoringRecord> findByStatusOrderByCreatedAtAsc(ScoringStatus status);
}
