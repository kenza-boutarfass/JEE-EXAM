package ma.ensam.bankcore.compliance.web;

import jakarta.validation.Valid;
import java.util.List;
import ma.ensam.bankcore.compliance.domain.ScoringStatus;
import ma.ensam.bankcore.compliance.dto.ComplianceDtos.CreditScoringRequest;
import ma.ensam.bankcore.compliance.dto.ComplianceDtos.CreditScoringResponse;
import ma.ensam.bankcore.compliance.dto.ComplianceDtos.KycRequest;
import ma.ensam.bankcore.compliance.dto.ComplianceDtos.KycResponse;
import ma.ensam.bankcore.compliance.service.ComplianceService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/compliance")
public class ComplianceController {

    private final ComplianceService complianceService;

    public ComplianceController(ComplianceService complianceService) {
        this.complianceService = complianceService;
    }

    @PostMapping("/kyc/verify")
    public ResponseEntity<KycResponse> verifyKyc(@Valid @RequestBody KycRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(complianceService.verifyKyc(request));
    }

    @GetMapping("/kyc/non-compliant")
    public List<KycResponse> listNonCompliantKyc() {
        return complianceService.listNonCompliantKyc();
    }

    @PostMapping("/scoring/evaluate")
    public ResponseEntity<CreditScoringResponse> evaluateCredit(@Valid @RequestBody CreditScoringRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(complianceService.evaluateCredit(request));
    }

    @GetMapping("/scoring")
    public List<CreditScoringResponse> listScorings(@RequestParam(required = false) ScoringStatus status) {
        return complianceService.listScorings(status);
    }

    @PostMapping("/scoring/reevaluate-pending")
    public ResponseEntity<Integer> triggerPendingReevaluation() {
        return ResponseEntity.ok(complianceService.reevaluatePendingCentralBankRequests());
    }

    @GetMapping(value = "/reports/regulatory.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadRegulatoryReport() {
        byte[] pdf = complianceService.generateRegulatoryPdf();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"bankcore-regulatory-report.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
