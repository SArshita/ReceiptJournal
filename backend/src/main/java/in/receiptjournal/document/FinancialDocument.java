package in.receiptjournal.document;

import in.receiptjournal.user.AppUser;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "financial_documents")
public class FinancialDocument {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false) private AppUser user;
    @Column(name = "file_name", nullable = false, length = 255) private String fileName;
    @Column(name = "storage_key", nullable = false, unique = true) private UUID storageKey;
    @Column(name = "content_type", nullable = false, length = 80) private String contentType;
    @Column(name = "file_size", nullable = false) private long fileSize;
    @Column(name = "file_hash", nullable = false, length = 64) private String fileHash;
    @Column(nullable = false, length = 30) private String category;
    @Column(name = "financial_year", length = 7) private String financialYear;
    @Column(length = 1000) private String notes;
    @Column(name = "expires_on") private LocalDate expiresOn;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected FinancialDocument() {}
    public FinancialDocument(AppUser user, String fileName, UUID storageKey, String contentType, long fileSize,
                             String fileHash, String category, String financialYear, String notes, LocalDate expiresOn) {
        this.id = UUID.randomUUID(); this.user = user; this.fileName = fileName; this.storageKey = storageKey;
        this.contentType = contentType; this.fileSize = fileSize; this.fileHash = fileHash; this.category = category;
        this.financialYear = financialYear; this.notes = notes; this.expiresOn = expiresOn; this.createdAt = Instant.now();
    }
    public UUID getId() { return id; }
    public String getFileName() { return fileName; }
    public UUID getStorageKey() { return storageKey; }
    public String getContentType() { return contentType; }
    public String getCategory() { return category; }
    public String getFinancialYear() { return financialYear; }
    public String getNotes() { return notes; }
    public LocalDate getExpiresOn() { return expiresOn; }
}
