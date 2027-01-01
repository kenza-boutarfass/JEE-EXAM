package ma.ensam.bankcore.fraud.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.ensam.bankcore.fraud.dto.FraudDtos.OperationAnalysisRequest;
import ma.ensam.bankcore.fraud.service.FraudDetectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "bankcore.fraud.jms.enabled", havingValue = "true", matchIfMissing = true)
public class OperationAnalysisJmsListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(OperationAnalysisJmsListener.class);

    private final FraudDetectionService fraudDetectionService;
    private final ObjectMapper objectMapper;

    public OperationAnalysisJmsListener(FraudDetectionService fraudDetectionService, ObjectMapper objectMapper) {
        this.fraudDetectionService = fraudDetectionService;
        this.objectMapper = objectMapper;
    }

    @JmsListener(destination = "${bankcore.fraud.jms.queue:operations.analyse}")
    public void onOperationToAnalyze(String payloadJson) {
        try {
            OperationAnalysisRequest request = objectMapper.readValue(payloadJson, OperationAnalysisRequest.class);
            fraudDetectionService.analyzeOperation(request);
        } catch (Exception ex) {
            LOGGER.error("Failed to process JMS message on operations.analyse: {}", ex.getMessage(), ex);
            throw new IllegalStateException("Cannot process fraud analysis message", ex);
        }
    }
}
