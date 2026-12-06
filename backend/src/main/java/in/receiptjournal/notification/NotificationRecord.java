package in.receiptjournal.notification;

import in.receiptjournal.user.AppUser;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class NotificationRecord {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false) private AppUser user;
    @Column(nullable = false, length = 160) private String title;
    @Column(nullable = false, length = 500) private String message;
    @Column(nullable = false) private boolean read;
    @Column(name = "dismissed_at") private Instant dismissedAt;
    @Column(name = "fingerprint", length = 64) private String fingerprint;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected NotificationRecord() {}
    public NotificationRecord(AppUser user, String title, String message, String fingerprint) {
        this.id = UUID.randomUUID(); this.user = user; this.title = title; this.message = message;
        this.fingerprint = fingerprint; this.createdAt = Instant.now();
    }
    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public boolean isRead() { return read; }
    public Instant getCreatedAt() { return createdAt; }
    public void markRead() { this.read = true; }
    public void dismiss() { this.dismissedAt = Instant.now(); }
}
