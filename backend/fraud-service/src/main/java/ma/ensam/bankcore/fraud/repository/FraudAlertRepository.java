package ma.ensam.bankcore.fraud.repository;

import java.util.List;
import java.util.Optional;
import ma.ensam.bankcore.fraud.domain.FraudAlert;
import ma.ensam.bankcore.fraud.domain.FraudAlertStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FraudAlertRepository extends JpaRepository<FraudAlert, Long> {

    Optional<FraudAlert> findByOperationRef(String operationRef);

    List<FraudAlert> findByClientIdOrderByDetectedAtDesc(Long clientId);

    List<FraudAlert> findByStatusOrderByDetectedAtDesc(FraudAlertStatus status);
}
