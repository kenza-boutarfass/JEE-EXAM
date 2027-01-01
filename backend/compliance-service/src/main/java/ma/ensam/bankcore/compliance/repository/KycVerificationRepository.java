package ma.ensam.bankcore.compliance.repository;

import java.util.List;
import ma.ensam.bankcore.compliance.domain.KycStatus;
import ma.ensam.bankcore.compliance.domain.KycVerification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KycVerificationRepository extends JpaRepository<KycVerification, Long> {

    List<KycVerification> findByStatusOrderByVerifiedAtDesc(KycStatus status);

    List<KycVerification> findByClientIdOrderByVerifiedAtDesc(Long clientId);
}
