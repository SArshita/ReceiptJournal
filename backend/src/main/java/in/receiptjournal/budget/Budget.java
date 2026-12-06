package in.receiptjournal.budget;

import in.receiptjournal.category.Category;
import in.receiptjournal.user.AppUser;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "budgets")
public class Budget {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false) private AppUser user;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id") private Category category;
    @Column(nullable = false, length = 100) private String name;
    @Column(nullable = false, precision = 18, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 10) private String period;
    @Column(name = "warning_threshold", nullable = false) private int warningThreshold;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected Budget() {}
    public Budget(AppUser user, Category category, String name, BigDecimal amount, String period, int warningThreshold) {
        this.id = UUID.randomUUID(); this.user = user; this.category = category; this.name = name;
        this.amount = amount; this.period = period; this.warningThreshold = warningThreshold;
        this.createdAt = Instant.now(); this.updatedAt = this.createdAt;
    }
    public UUID getId() { return id; }
    public Category getCategory() { return category; }
    public String getName() { return name; }
    public BigDecimal getAmount() { return amount; }
    public String getPeriod() { return period; }
    public int getWarningThreshold() { return warningThreshold; }
    public void update(Category category, String name, BigDecimal amount, String period, int warningThreshold) {
        this.category = category; this.name = name; this.amount = amount; this.period = period;
        this.warningThreshold = warningThreshold; this.updatedAt = Instant.now();
    }
}
