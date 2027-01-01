package ma.ensam.bankcore.fraud.web;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import ma.ensam.bankcore.fraud.domain.FraudAlertStatus;
import ma.ensam.bankcore.fraud.dto.FraudDtos.AlertTransitionRequest;
import ma.ensam.bankcore.fraud.dto.FraudDtos.AnalysisResponse;
import ma.ensam.bankcore.fraud.dto.FraudDtos.FraudAlertResponse;
import ma.ensam.bankcore.fraud.dto.FraudDtos.OperationAnalysisRequest;
import ma.ensam.bankcore.fraud.service.FraudDetectionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/fraud")
public class FraudController {

    private final FraudDetectionService fraudDetectionService;

    public FraudController(FraudDetectionService fraudDetectionService) {
        this.fraudDetectionService = fraudDetectionService;
    }

    @PostMapping("/operations/analyze")
    public ResponseEntity<AnalysisResponse> analyzeOperation(@Valid @RequestBody OperationAnalysisRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fraudDetectionService.analyzeOperation(request));
    }

    @GetMapping("/alerts")
    public List<FraudAlertResponse> listAlerts(
            @RequestParam(required = false) FraudAlertStatus status,
            @RequestParam(required = false) Long clientId
    ) {
        return fraudDetectionService.listAlerts(status, clientId);
    }

    @GetMapping("/alerts/{alertId}")
    public FraudAlertResponse getAlert(@PathVariable Long alertId) {
        return fraudDetectionService.getAlert(alertId);
    }

    @PatchMapping("/alerts/{alertId}/transition")
    public FraudAlertResponse transitionAlert(
            @PathVariable Long alertId,
            @Valid @RequestBody AlertTransitionRequest request
    ) {
        return fraudDetectionService.transitionAlert(alertId, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleConflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
    }
}
