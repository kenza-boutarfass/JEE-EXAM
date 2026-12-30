package ma.ensam.bankcore.core.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "client_portfolio_assignments")
public class ClientPortfolioAssignment {
    @Id
    @Column(name = "client_id")
    private Long clientId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "client_id")
    private Client client;

    @NotBlank
    @Size(max = 80)
    @Column(name = "advisor_username", nullable = false, length = 80)
    private String advisorUsername;

    @NotNull
    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;

    protected ClientPortfolioAssignment() {
    }

    public ClientPortfolioAssignment(Client client, String advisorUsername, Instant assignedAt) {
        this.client = Objects.requireNonNull(client, "client is required");
        this.clientId = client.getId();
        this.advisorUsername = Objects.requireNonNull(advisorUsername, "advisorUsername is required").trim();
        this.assignedAt = Objects.requireNonNull(assignedAt, "assignedAt is required");
    }

    public Long getClientId() { return clientId; }
    public Client getClient() { return client; }
    public String getAdvisorUsername() { return advisorUsername; }
    public Instant getAssignedAt() { return assignedAt; }

    public void reassign(String advisorUsername, Instant assignedAt) {
        this.advisorUsername = Objects.requireNonNull(advisorUsername, "advisorUsername is required").trim();
        this.assignedAt = Objects.requireNonNull(assignedAt, "assignedAt is required");
    }
}
