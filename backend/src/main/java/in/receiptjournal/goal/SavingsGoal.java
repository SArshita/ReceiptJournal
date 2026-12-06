package in.receiptjournal.goal;

import in.receiptjournal.user.AppUser;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "savings_goals")
public class SavingsGoal {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false) private AppUser user;
    @Column(nullable = false, length = 100) private String name;
    @Column(name = "target_amount", nullable = false, precision = 18, scale = 2) private BigDecimal targetAmount;
    @Column(name = "saved_amount", nullable = false, precision = 18, scale = 2) private BigDecimal savedAmount;
    @Column(name = "target_date") private LocalDate targetDate;
    @Column(nullable = false, length = 7) private String color;
    @Column(nullable = false) private boolean completed;
    @Column(nullable = false) private boolean archived;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected SavingsGoal() {}
    public SavingsGoal(AppUser user, String name, BigDecimal targetAmount, BigDecimal savedAmount, LocalDate targetDate, String color) {
        this.id = UUID.randomUUID(); this.user = user; this.name = name; this.targetAmount = targetAmount;
        this.savedAmount = savedAmount; this.targetDate = targetDate; this.color = color;
        this.completed = savedAmount.compareTo(targetAmount) >= 0; this.createdAt = Instant.now(); this.updatedAt = this.createdAt;
    }
    public UUID getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getTargetAmount() { return targetAmount; }
    public BigDecimal getSavedAmount() { return savedAmount; }
    public LocalDate getTargetDate() { return targetDate; }
    public String getColor() { return color; }
    public boolean isCompleted() { return completed; }
    public boolean isArchived() { return archived; }
    public void update(String name, BigDecimal targetAmount, LocalDate targetDate, String color) {
        this.name = name; this.targetAmount = targetAmount; this.targetDate = targetDate; this.color = color;
        this.completed = savedAmount.compareTo(targetAmount) >= 0; this.updatedAt = Instant.now();
    }
    public void contribute(BigDecimal amount) {
        this.savedAmount = this.savedAmount.add(amount).setScale(2, java.math.RoundingMode.HALF_UP);
        if (this.savedAmount.signum() < 0) throw new IllegalArgumentException("A withdrawal cannot exceed the amount already saved.");
        this.completed = this.savedAmount.compareTo(targetAmount) >= 0; this.updatedAt = Instant.now();
    }
    public void archive() { this.archived = true; this.updatedAt = Instant.now(); }
}
