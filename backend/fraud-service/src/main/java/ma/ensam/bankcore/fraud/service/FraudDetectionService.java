package ma.ensam.bankcore.fraud.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import ma.ensam.bankcore.fraud.domain.AnalyzedOperation;
import ma.ensam.bankcore.fraud.domain.FraudAlert;
import ma.ensam.bankcore.fraud.domain.FraudAlertStatus;
import ma.ensam.bankcore.fraud.dto.FraudDtos.AlertTransitionRequest;
import ma.ensam.bankcore.fraud.dto.FraudDtos.AnalysisResponse;
import ma.ensam.bankcore.fraud.dto.FraudDtos.FraudAlertResponse;
import ma.ensam.bankcore.fraud.dto.FraudDtos.OperationAnalysisRequest;
import ma.ensam.bankcore.fraud.repository.AnalyzedOperationRepository;
import ma.ensam.bankcore.fraud.repository.FraudAlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FraudDetectionService {

    private static final BigDecimal SPIKE_MULTIPLIER = new BigDecimal("10");
    private static final int MULTI_COUNTRY_THRESHOLD = 3;
    private static final Duration MULTI_COUNTRY_WINDOW = Duration.ofHours(1);

    private final AnalyzedOperationRepository operationRepository;
    private final FraudAlertRepository alertRepository;
    private final CardBlockingClient cardBlockingClient;
    private final FraudNotificationDispatcher notificationDispatcher;

    public FraudDetectionService(
            AnalyzedOperationRepository operationRepository,
            FraudAlertRepository alertRepository,
            CardBlockingClient cardBlockingClient,
            FraudNotificationDispatcher notificationDispatcher
    ) {
        this.operationRepository = operationRepository;
        this.alertRepository = alertRepository;
        this.cardBlockingClient = cardBlockingClient;
        this.notificationDispatcher = notificationDispatcher;
    }

    @Transactional
    public AnalysisResponse analyzeOperation(OperationAnalysisRequest request) {
        Optional<AnalyzedOperation> existing = operationRepository.findByOperationRef(request.operationRef());
        if (existing.isPresent()) {
            AnalyzedOperation op = existing.get();
            FraudAlertResponse alertDto = alertRepository.findByOperationRef(op.getOperationRef())
                    .map(this::toAlertResponse)
                    .orElse(null);
            return new AnalysisResponse(
                    op.getId(),
                    op.getOperationRef(),
                    op.getRiskScore(),
                    op.isSuspicious(),
                    alertDto != null ? alertDto.reason() : "ALREADY_ANALYZED",
                    alertDto
            );
        }

        Instant occurredAt = request.occurredAt() != null ? request.occurredAt() : Instant.now();
        String normalizedCountry = request.countryCode().trim().toUpperCase(Locale.ROOT);

        List<AnalyzedOperation> history = operationRepository.findByClientIdOrderByOccurredAtDesc(request.clientId());
        List<String> reasons = new ArrayList<>();
        int score = 0;

        // RM-05 Rule 1: amount > 10x client historical average
        if (!history.isEmpty()) {
            BigDecimal sum = history.stream()
                    .map(AnalyzedOperation::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal average = sum.divide(BigDecimal.valueOf(history.size()), 4, RoundingMode.HALF_UP);
            BigDecimal threshold = average.multiply(SPIKE_MULTIPLIER);
            if (average.compareTo(BigDecimal.ZERO) > 0 && request.amount().compareTo(threshold) > 0) {
                score += 70;
                reasons.add("AMOUNT_GT_10X_AVG(amount=" + request.amount() + ",avg=" + average.setScale(2, RoundingMode.HALF_UP) + ")");
            }
        }

        // RM-05 Rule 2: 3 distinct countries within 1 hour
        Instant windowStart = occurredAt.minus(MULTI_COUNTRY_WINDOW);
        List<AnalyzedOperation> recentWindow = operationRepository.findByClientIdAndOccurredAtBetween(
                request.clientId(),
                windowStart,
                occurredAt
        );
        Set<String> distinctCountries = new HashSet<>();
        distinctCountries.add(normalizedCountry);
        for (AnalyzedOperation op : recentWindow) {
            distinctCountries.add(op.getCountryCode().trim().toUpperCase(Locale.ROOT));
        }
        if (distinctCountries.size() >= MULTI_COUNTRY_THRESHOLD) {
            score += 80;
            reasons.add("MULTI_COUNTRY_1H(" + String.join(",", distinctCountries) + ")");
        }

        int cappedScore = Math.min(100, score);
        boolean suspicious = !reasons.isEmpty();

        AnalyzedOperation savedOp = new AnalyzedOperation();
        savedOp.setOperationRef(request.operationRef());
        savedOp.setClientId(request.clientId());
        savedOp.setCardId(request.cardId());
        savedOp.setAmount(request.amount());
        savedOp.setCurrency(request.currency() != null && !request.currency().isBlank() ? request.currency() : "MAD");
        savedOp.setCountryCode(normalizedCountry);
        savedOp.setMerchantName(request.merchantName());
        savedOp.setOccurredAt(occurredAt);
        savedOp.setRiskScore(cappedScore);
        savedOp.setSuspicious(suspicious);
        savedOp = operationRepository.save(savedOp);

        if (!suspicious) {
            return new AnalysisResponse(
                    savedOp.getId(),
                    savedOp.getOperationRef(),
                    cappedScore,
                    false,
                    "NORMAL",
                    null
            );
        }

        String combinedReason = String.join(" ; ", reasons);
        Instant detectedAt = Instant.now();

        FraudAlert alert = new FraudAlert();
        alert.setOperationId(savedOp.getId());
        alert.setOperationRef(savedOp.getOperationRef());
        alert.setClientId(savedOp.getClientId());
        alert.setCardId(savedOp.getCardId());
        alert.setStatus(FraudAlertStatus.DETECTEE);
        alert.setRiskScore(cappedScore);
        alert.setReason(combinedReason);
        alert.setDetectedAt(detectedAt);

        if (savedOp.getCardId() != null) {
            boolean blocked = cardBlockingClient.blockCardPreventively(
                    savedOp.getCardId(),
                    "RM-05 preventive fraud block: " + combinedReason
            );
            alert.setPreventiveCardBlocked(blocked);
        }

        alert = alertRepository.save(alert);

        Instant notifiedAt = notificationDispatcher.dispatchRealtimeAndEmail(alert);
        long delayMs = Math.max(0L, Duration.between(detectedAt, notifiedAt).toMillis());
        alert.setNotifiedAt(notifiedAt);
        alert.setNotificationDelayMs(delayMs);
        alert = alertRepository.save(alert);

        return new AnalysisResponse(
                savedOp.getId(),
                savedOp.getOperationRef(),
                cappedScore,
                true,
                combinedReason,
                toAlertResponse(alert)
        );
    }

    @Transactional
    public FraudAlertResponse transitionAlert(Long alertId, AlertTransitionRequest request) {
        FraudAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Fraud alert not found: " + alertId));

        if (!alert.getStatus().canTransitionTo(request.targetStatus())) {
            throw new IllegalStateException(
                    "Invalid fraud alert transition from " + alert.getStatus() + " to " + request.targetStatus()
            );
        }

        alert.setStatus(request.targetStatus());
        alert.setAnalystUsername(request.analystUsername());
        if (request.comment() != null && !request.comment().isBlank()) {
            alert.setResolutionComment(request.comment());
        }
        return toAlertResponse(alertRepository.save(alert));
    }

    @Transactional(readOnly = true)
    public List<FraudAlertResponse> listAlerts(FraudAlertStatus status, Long clientId) {
        List<FraudAlert> alerts;
        if (clientId != null) {
            alerts = alertRepository.findByClientIdOrderByDetectedAtDesc(clientId);
        } else if (status != null) {
            alerts = alertRepository.findByStatusOrderByDetectedAtDesc(status);
        } else {
            alerts = alertRepository.findAll();
        }
        return alerts.stream().map(this::toAlertResponse).toList();
    }

    @Transactional(readOnly = true)
    public FraudAlertResponse getAlert(Long alertId) {
        FraudAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Fraud alert not found: " + alertId));
        return toAlertResponse(alert);
    }

    private FraudAlertResponse toAlertResponse(FraudAlert alert) {
        return new FraudAlertResponse(
                alert.getId(),
                alert.getOperationId(),
                alert.getOperationRef(),
                alert.getClientId(),
                alert.getCardId(),
                alert.getStatus(),
                alert.getRiskScore(),
                alert.getReason(),
                alert.getDetectedAt(),
                alert.getNotifiedAt(),
                alert.getNotificationDelayMs(),
                alert.isPreventiveCardBlocked(),
                alert.getAnalystUsername(),
                alert.getResolutionComment(),
                alert.getUpdatedAt()
        );
    }
}
