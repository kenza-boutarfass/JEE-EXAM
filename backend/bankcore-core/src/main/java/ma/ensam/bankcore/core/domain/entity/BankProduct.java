package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "bank_products")
public class BankProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 32)
    @Column(name = "code", nullable = false, unique = true, length = 32)
    private String code;

    @NotBlank
    @Size(max = 120)
    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "product_type", nullable = false, length = 24)
    private BankProductType productType;

    @NotNull
    @Column(name = "base_rate_percent", nullable = false, precision = 7, scale = 4)
    private BigDecimal baseRatePercent;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected BankProduct() {
    }

    public BankProduct(String code, String name, BankProductType productType, BigDecimal baseRatePercent) {
        this.code = Objects.requireNonNull(code, "code is required").trim().toUpperCase();
        this.name = Objects.requireNonNull(name, "name is required").trim();
        this.productType = Objects.requireNonNull(productType, "productType is required");
        this.baseRatePercent = baseRatePercent == null ? BigDecimal.ZERO : baseRatePercent;
        this.active = true;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public BankProductType getProductType() { return productType; }
    public BigDecimal getBaseRatePercent() { return baseRatePercent; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }

    @PrePersist
    private void beforeInsert() {
        this.createdAt = Instant.now();
    }
}
