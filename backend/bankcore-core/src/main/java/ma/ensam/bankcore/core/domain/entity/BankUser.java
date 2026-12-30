package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "bank_users")
public class BankUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 80)
    @Column(name = "username", nullable = false, unique = true, length = 80)
    private String username;

    @NotBlank
    @Size(max = 120)
    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @NotBlank
    @Size(max = 140)
    @Column(name = "email", nullable = false, length = 140)
    private String email;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 24)
    private BankRole role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id")
    private Agency agency;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected BankUser() {
    }

    public BankUser(String username, String fullName, String email, BankRole role, Agency agency) {
        this.username = Objects.requireNonNull(username, "username is required").trim();
        this.fullName = Objects.requireNonNull(fullName, "fullName is required").trim();
        this.email = Objects.requireNonNull(email, "email is required").trim();
        this.role = Objects.requireNonNull(role, "role is required");
        this.agency = agency;
        this.active = true;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public BankRole getRole() { return role; }
    public Agency getAgency() { return agency; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }

    public void changeRole(BankRole newRole) {
        this.role = Objects.requireNonNull(newRole, "newRole is required");
    }

    @PrePersist
    private void beforeInsert() {
        this.createdAt = Instant.now();
    }
}
