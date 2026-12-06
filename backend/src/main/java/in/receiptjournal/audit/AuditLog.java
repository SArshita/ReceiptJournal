package in.receiptjournal.audit;

import in.receiptjournal.user.AppUser;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false) private AppUser user;
    @Column(nullable = false, length = 40) private String action;
    @Column(name = "resource_type", nullable = false, length = 40) private String resourceType;
    @Column(name = "resource_id", nullable = false) private UUID resourceId;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected AuditLog() {}
    public AuditLog(AppUser user, String action, String resourceType, UUID resourceId) {
        this.id = UUID.randomUUID(); this.user = user; this.action = action;
        this.resourceType = resourceType; this.resourceId = resourceId; this.createdAt = Instant.now();
    }
}
