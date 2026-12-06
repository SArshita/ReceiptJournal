package in.receiptjournal.receipt;

import in.receiptjournal.transaction.FinancialTransaction;
import in.receiptjournal.user.AppUser;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "receipts")
public class ReceiptRecord {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false) private AppUser user;
    @Column(name = "file_name", nullable = false, length = 255) private String fileName;
    @Column(name = "storage_key", nullable = false, unique = true) private UUID storageKey;
    @Column(name = "content_type", nullable = false, length = 80) private String contentType;
    @Column(name = "file_size", nullable = false) private long fileSize;
    @Column(name = "file_hash", nullable = false, length = 64) private String fileHash;
    @Column(nullable = false, length = 120) private String merchant;
    @Column(nullable = false, precision = 18, scale = 2) private BigDecimal amount;
    @Column(name = "purchased_at", nullable = false) private Instant purchasedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id") private FinancialTransaction transaction;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected ReceiptRecord() {}
    public ReceiptRecord(AppUser user, String fileName, UUID storageKey, String contentType, long fileSize,
                         String fileHash, String merchant, BigDecimal amount, Instant purchasedAt) {
        this.id = UUID.randomUUID(); this.user = user; this.fileName = fileName; this.storageKey = storageKey;
        this.contentType = contentType; this.fileSize = fileSize; this.fileHash = fileHash;
        this.merchant = merchant; this.amount = amount; this.purchasedAt = purchasedAt; this.createdAt = Instant.now();
    }
    public UUID getId() { return id; }
    public String getFileName() { return fileName; }
    public UUID getStorageKey() { return storageKey; }
    public String getContentType() { return contentType; }
    public String getMerchant() { return merchant; }
    public BigDecimal getAmount() { return amount; }
    public Instant getPurchasedAt() { return purchasedAt; }
    public FinancialTransaction getTransaction() { return transaction; }
    public void link(FinancialTransaction transaction) { this.transaction = transaction; }
}
