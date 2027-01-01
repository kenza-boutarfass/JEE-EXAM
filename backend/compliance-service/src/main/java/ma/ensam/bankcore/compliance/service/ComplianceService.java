package ma.ensam.bankcore.compliance.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import ma.ensam.bankcore.centralbank.CentralBankScoreResult;
import ma.ensam.bankcore.compliance.domain.CreditScoringRecord;
import ma.ensam.bankcore.compliance.domain.KycStatus;
import ma.ensam.bankcore.compliance.domain.KycVerification;
import ma.ensam.bankcore.compliance.domain.ScoringStatus;
import ma.ensam.bankcore.compliance.dto.ComplianceDtos.CreditScoringRequest;
import ma.ensam.bankcore.compliance.dto.ComplianceDtos.CreditScoringResponse;
import ma.ensam.bankcore.compliance.dto.ComplianceDtos.KycRequest;
import ma.ensam.bankcore.compliance.dto.ComplianceDtos.KycResponse;
import ma.ensam.bankcore.compliance.repository.CreditScoringRecordRepository;
import ma.ensam.bankcore.compliance.repository.KycVerificationRepository;
import ma.ensam.bankcore.compliance.soap.CentralBankCircuitBreaker;
import ma.ensam.bankcore.compliance.soap.CentralBankClient;
import ma.ensam.bankcore.compliance.soap.CentralBankUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComplianceService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ComplianceService.class);

    private final KycVerificationRepository kycRepository;
    private final CreditScoringRecordRepository scoringRepository;
    private final CentralBankClient centralBankClient;
    private final CentralBankCircuitBreaker circuitBreaker;
    private final RegulatoryPdfGenerator pdfGenerator;
    private final int minCreditScore;

    public ComplianceService(
            KycVerificationRepository kycRepository,
            CreditScoringRecordRepository scoringRepository,
            CentralBankClient centralBankClient,
            CentralBankCircuitBreaker circuitBreaker,
            RegulatoryPdfGenerator pdfGenerator,
            @Value("${bankcore.compliance.min-credit-score:550}") int minCreditScore
    ) {
        this.kycRepository = kycRepository;
        this.scoringRepository = scoringRepository;
        this.centralBankClient = centralBankClient;
        this.circuitBreaker = circuitBreaker;
        this.pdfGenerator = pdfGenerator;
        this.minCreditScore = minCreditScore;
    }

    @Transactional
    public KycResponse verifyKyc(KycRequest request) {
        List<String> missing = new ArrayList<>();
        if (!request.identityDocumentProvided()) {
            missing.add("PIECE_IDENTITE");
        }
        if (!request.proofOfAddressProvided()) {
            missing.add("JUSTIFICATIF_DOMICILE");
        }
        if (!request.incomeProofProvided()) {
            missing.add("JUSTIFICATIF_REVENUS");
        }

        KycVerification verification = new KycVerification();
        verification.setClientId(request.clientId());
        verification.setCin(request.cin().trim().toUpperCase());
        verification.setFullName(request.fullName().trim());
        verification.setIdentityDocumentProvided(request.identityDocumentProvided());
        verification.setProofOfAddressProvided(request.proofOfAddressProvided());
        verification.setIncomeProofProvided(request.incomeProofProvided());
        verification.setStatus(missing.isEmpty() ? KycStatus.CONFORME : KycStatus.NON_CONFORME);
        verification.setMissingItems(missing.isEmpty() ? null : String.join(", ", missing));

        return toKycResponse(kycRepository.save(verification));
    }

    @Transactional(readOnly = true)
    public List<KycResponse> listNonCompliantKyc() {
        return kycRepository.findByStatusOrderByVerifiedAtDesc(KycStatus.NON_CONFORME)
                .stream()
                .map(this::toKycResponse)
                .toList();
    }

    @Transactional
    public CreditScoringResponse evaluateCredit(CreditScoringRequest request) {
        CreditScoringRecord record = scoringRepository.findByCreditRequestRef(request.creditRequestRef())
                .orElseGet(CreditScoringRecord::new);

        record.setCreditRequestRef(request.creditRequestRef());
        record.setClientId(request.clientId());
        record.setCin(request.cin().trim().toUpperCase());
        record.setRequestedAmount(request.requestedAmount());
        record.setExistingExposure(request.existingExposure());

        applyCentralBankEvaluation(record);
        return toScoringResponse(scoringRepository.save(record));
    }

    @Scheduled(fixedDelayString = "${bankcore.compliance.reevaluation-fixed-delay-ms:60000}")
    @Transactional
    public int reevaluatePendingCentralBankRequests() {
        List<CreditScoringRecord> pending = scoringRepository.findByStatusOrderByCreatedAtAsc(
                ScoringStatus.EN_ATTENTE_BANQUE_CENTRALE
        );
        int resolved = 0;
        for (CreditScoringRecord record : pending) {
            record.setRetryCount(record.getRetryCount() + 1);
            applyCentralBankEvaluation(record);
            scoringRepository.save(record);
            if (record.getStatus() != ScoringStatus.EN_ATTENTE_BANQUE_CENTRALE) {
                resolved++;
            }
        }
        return resolved;
    }

    @Transactional(readOnly = true)
    public List<CreditScoringResponse> listScorings(ScoringStatus status) {
        List<CreditScoringRecord> records = status == null
                ? scoringRepository.findAll()
                : scoringRepository.findByStatusOrderByCreatedAtAsc(status);
        return records.stream().map(this::toScoringResponse).toList();
    }

    @Transactional(readOnly = true)
    public byte[] generateRegulatoryPdf() {
        List<KycVerification> nonCompliant = kycRepository.findByStatusOrderByVerifiedAtDesc(KycStatus.NON_CONFORME);
        List<CreditScoringRecord> scorings = scoringRepository.findAll();
        return pdfGenerator.generateRegulatoryReport(nonCompliant, scorings);
    }

    private void applyCentralBankEvaluation(CreditScoringRecord record) {
        record.setLastCheckedAt(Instant.now());

        if (circuitBreaker.isOpen()) {
            record.setStatus(ScoringStatus.EN_ATTENTE_BANQUE_CENTRALE);
            record.setDecisionReason("Circuit breaker ouvert : Banque centrale temporairement indisponible");
            return;
        }

        try {
            CentralBankScoreResult soapResult = centralBankClient.evaluate(record.getCin(), record.getRequestedAmount());
            circuitBreaker.recordSuccess();

            record.setCentralBankScore(soapResult.getCreditScore());
            record.setBlacklisted(soapResult.isBlacklisted());
            record.setMaxAllowedExposure(soapResult.getMaxAllowedExposure());
            record.setCentralBankRef(soapResult.getReferenceCode());

            BigDecimal totalExposure = record.getExistingExposure().add(record.getRequestedAmount());

            if (soapResult.isBlacklisted()) {
                record.setStatus(ScoringStatus.REFUSE_LISTE_NOIRE);
                record.setDecisionReason("Client inscrit sur la liste noire Banque centrale");
            } else if (soapResult.getCreditScore() < minCreditScore) {
                record.setStatus(ScoringStatus.REFUSE_SCORE_INSUFFISANT);
                record.setDecisionReason("Score Banque centrale insuffisant (" + soapResult.getCreditScore() + " < " + minCreditScore + ")");
            } else if (soapResult.getMaxAllowedExposure() != null
                    && totalExposure.compareTo(soapResult.getMaxAllowedExposure()) > 0) {
                record.setStatus(ScoringStatus.REFUSE_PLAFOND_ENCOURS);
                record.setDecisionReason("Encours total (" + totalExposure + ") depasse le plafond Banque centrale (" + soapResult.getMaxAllowedExposure() + ")");
            } else {
                record.setStatus(ScoringStatus.APPROUVE);
                record.setDecisionReason("Scoring Banque centrale conforme (score=" + soapResult.getCreditScore() + ")");
            }
        } catch (CentralBankUnavailableException ex) {
            circuitBreaker.recordFailure();
            LOGGER.warn("Central Bank SOAP unreachable for ref={}: {}", record.getCreditRequestRef(), ex.getMessage());
            record.setStatus(ScoringStatus.EN_ATTENTE_BANQUE_CENTRALE);
            record.setDecisionReason("Banque centrale indisponible — reevaluation automatique planifiee");
        }
    }

    private KycResponse toKycResponse(KycVerification entity) {
        return new KycResponse(
                entity.getId(),
                entity.getClientId(),
                entity.getCin(),
                entity.getFullName(),
                entity.getStatus(),
                entity.getMissingItems(),
                entity.getVerifiedAt()
        );
    }

    private CreditScoringResponse toScoringResponse(CreditScoringRecord entity) {
        return new CreditScoringResponse(
                entity.getId(),
                entity.getCreditRequestRef(),
                entity.getClientId(),
                entity.getCin(),
                entity.getRequestedAmount(),
                entity.getExistingExposure(),
                entity.getCentralBankScore(),
                entity.getBlacklisted(),
                entity.getMaxAllowedExposure(),
                entity.getCentralBankRef(),
                entity.getStatus(),
                entity.getDecisionReason(),
                entity.getRetryCount(),
                entity.getLastCheckedAt()
        );
    }
}
