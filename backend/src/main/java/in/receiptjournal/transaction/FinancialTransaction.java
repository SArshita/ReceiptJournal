package in.receiptjournal.transaction;

import in.receiptjournal.account.Account;
import in.receiptjournal.category.Category;
import in.receiptjournal.user.AppUser;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class FinancialTransaction {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false) private AppUser user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false) private Account account;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_account_id") private Account destinationAccount;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id") private Category category;
    @Column(nullable = false, length = 20) private String type;
    @Column(nullable = false, precision = 18, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 3) private String currency;
    @Column(nullable = false, length = 160) private String title;
    @Column(length = 1000) private String description;
    @Column(name = "merchant_name", length = 120) private String merchantName;
    @Column(name = "payment_method", length = 40) private String paymentMethod;
    @Column(name = "occurred_at", nullable = false) private Instant occurredAt;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected FinancialTransaction() {}
    public FinancialTransaction(AppUser user, Account account, Account destinationAccount, Category category,
                                String type, BigDecimal amount, String currency, String title,
                                String description, String merchantName, String paymentMethod, Instant occurredAt) {
        this.id = UUID.randomUUID(); this.user = user; this.account = account;
        this.destinationAccount = destinationAccount; this.category = category; this.type = type;
        this.amount = amount; this.currency = currency; this.title = title; this.description = description;
        this.merchantName = merchantName; this.paymentMethod = paymentMethod; this.occurredAt = occurredAt;
        this.createdAt = Instant.now(); this.updatedAt = this.createdAt;
    }
    public UUID getId() { return id; }
    public AppUser getUser() { return user; }
    public Account getAccount() { return account; }
    public Account getDestinationAccount() { return destinationAccount; }
    public Category getCategory() { return category; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getMerchantName() { return merchantName; }
    public String getPaymentMethod() { return paymentMethod; }
    public Instant getOccurredAt() { return occurredAt; }
    public void updateFrom(FinancialTransaction replacement) {
        this.account = replacement.account;
        this.destinationAccount = replacement.destinationAccount;
        this.category = replacement.category;
        this.type = replacement.type;
        this.amount = replacement.amount;
        this.currency = replacement.currency;
        this.title = replacement.title;
        this.description = replacement.description;
        this.merchantName = replacement.merchantName;
        this.paymentMethod = replacement.paymentMethod;
        this.occurredAt = replacement.occurredAt;
        this.updatedAt = Instant.now();
    }
}
