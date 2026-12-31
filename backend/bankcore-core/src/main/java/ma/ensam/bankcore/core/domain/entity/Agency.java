package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "agencies")
public class Agency {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 24)
    @Column(name = "code", nullable = false, unique = true, length = 24)
    private String code;

    @NotBlank
    @Size(max = 120)
    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @NotBlank
    @Size(max = 80)
    @Column(name = "city", nullable = false, length = 80)
    private String city;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @ManyToMany
    @JoinTable(
            name = "agency_products",
            joinColumns = @JoinColumn(name = "agency_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private Set<BankProduct> offeredProducts = new HashSet<>();

    protected Agency() {
    }

    public Agency(String code, String name, String city) {
        this.code = Objects.requireNonNull(code, "code is required").trim().toUpperCase();
        this.name = Objects.requireNonNull(name, "name is required").trim();
        this.city = Objects.requireNonNull(city, "city is required").trim();
        this.active = true;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Set<BankProduct> getOfferedProducts() { return Collections.unmodifiableSet(offeredProducts); }

    public void offerProduct(BankProduct product) {
        this.offeredProducts.add(Objects.requireNonNull(product, "product is required"));
    }

    public void deactivate() { this.active = false; }

    @PrePersist
    private void beforeInsert() {
        this.createdAt = Instant.now();
    }
}
