package ma.ensam.bankcore.core.dto.messaging;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransferEventDto implements Serializable {
    private String transferId;
    private String sourceAccountId;
    private String beneficiaryAccountId;
    private BigDecimal amount;
    private String status;
    private LocalDateTime eventTimestamp;

    public TransferEventDto() {}

    public TransferEventDto(String transferId, String sourceAccountId, String beneficiaryAccountId, BigDecimal amount, String status) {
        this.transferId = transferId;
        this.sourceAccountId = sourceAccountId;
        this.beneficiaryAccountId = beneficiaryAccountId;
        this.amount = amount;
        this.status = status;
        this.eventTimestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public String getTransferId() { return transferId; }
    public void setTransferId(String transferId) { this.transferId = transferId; }
    public String getSourceAccountId() { return sourceAccountId; }
    public void setSourceAccountId(String sourceAccountId) { this.sourceAccountId = sourceAccountId; }
    public String getBeneficiaryAccountId() { return beneficiaryAccountId; }
    public void setBeneficiaryAccountId(String beneficiaryAccountId) { this.beneficiaryAccountId = beneficiaryAccountId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(LocalDateTime eventTimestamp) { this.eventTimestamp = eventTimestamp; }
}
