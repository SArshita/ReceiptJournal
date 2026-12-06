package in.receiptjournal.goal;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "goal_contributions")
public class GoalContribution {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goal_id", nullable = false) private SavingsGoal goal;
    @Column(nullable = false, precision = 18, scale = 2) private BigDecimal amount;
    @Column(length = 300) private String note;
    @Column(name = "contributed_at", nullable = false) private Instant contributedAt;

    protected GoalContribution() {}
    public GoalContribution(SavingsGoal goal, BigDecimal amount, String note) {
        this.id = UUID.randomUUID(); this.goal = goal; this.amount = amount; this.note = note; this.contributedAt = Instant.now();
    }
    public UUID getId() { return id; }
    public BigDecimal getAmount() { return amount; }
    public String getNote() { return note; }
    public Instant getContributedAt() { return contributedAt; }
}
