package in.receiptjournal.account;

import in.receiptjournal.user.AppUser;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "accounts")
public class Account {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false) private AppUser user;
    @Column(nullable = false, length = 100) private String name;
    @Column(nullable = false, length = 30) private String type;
    @Column(nullable = false, length = 3) private String currency;
    @Column(nullable = false, precision = 18, scale = 2) private BigDecimal balance;
    @Column(name = "credit_limit", precision = 18, scale = 2) private BigDecimal creditLimit;
    @Column(nullable = false) private boolean archived;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected Account() {}
    public Account(AppUser user, String name, String type, String currency, BigDecimal balance, BigDecimal creditLimit) {
        this.id = UUID.randomUUID(); this.user = user; this.name = name; this.type = type;
        this.currency = currency; this.balance = balance; this.creditLimit = creditLimit;
        this.createdAt = Instant.now(); this.updatedAt = this.createdAt;
    }
    public UUID getId() { return id; }
    public AppUser getUser() { return user; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getCurrency() { return currency; }
    public BigDecimal getBalance() { return balance; }
    public BigDecimal getCreditLimit() { return creditLimit; }
    public boolean isArchived() { return archived; }
    public void changeBalance(BigDecimal delta) {
        this.balance = this.balance.add(delta).setScale(2, java.math.RoundingMode.HALF_UP);
        this.updatedAt = Instant.now();
    }
    public void update(String name, String type, String currency, BigDecimal creditLimit) {
        this.name = name; this.type = type; this.currency = currency;
        this.creditLimit = creditLimit; this.updatedAt = Instant.now();
    }
    public void archive() { this.archived = true; this.updatedAt = Instant.now(); }
}
