package ma.ensam.bankcore.compliance.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "kyc_verifications")
public class KycVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Column(nullable = false, length = 32)
    private String cin;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "identity_document_provided", nullable = false)
    private boolean identityDocumentProvided;

    @Column(name = "proof_of_address_provided", nullable = false)
    private boolean proofOfAddressProvided;

    @Column(name = "income_proof_provided", nullable = false)
    private boolean incomeProofProvided;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private KycStatus status;

    @Column(name = "missing_items", length = 300)
    private String missingItems;

    @Column(name = "verified_at", nullable = false, updatable = false)
    private Instant verifiedAt;

    @PrePersist
    void onCreate() {
        this.verifiedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public boolean isIdentityDocumentProvided() {
        return identityDocumentProvided;
    }

    public void setIdentityDocumentProvided(boolean identityDocumentProvided) {
        this.identityDocumentProvided = identityDocumentProvided;
    }

    public boolean isProofOfAddressProvided() {
        return proofOfAddressProvided;
    }

    public void setProofOfAddressProvided(boolean proofOfAddressProvided) {
        this.proofOfAddressProvided = proofOfAddressProvided;
    }

    public boolean isIncomeProofProvided() {
        return incomeProofProvided;
    }

    public void setIncomeProofProvided(boolean incomeProofProvided) {
        this.incomeProofProvided = incomeProofProvided;
    }

    public KycStatus getStatus() {
        return status;
    }

    public void setStatus(KycStatus status) {
        this.status = status;
    }

    public String getMissingItems() {
        return missingItems;
    }

    public void setMissingItems(String missingItems) {
        this.missingItems = missingItems;
    }

    public Instant getVerifiedAt() {
        return verifiedAt;
    }
}
