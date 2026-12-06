package in.receiptjournal.audit;

import in.receiptjournal.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuditService {
    private final AuditLogRepository logs;
    private final UserRepository users;
    public AuditService(AuditLogRepository logs, UserRepository users) { this.logs = logs; this.users = users; }
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(UUID userId, String action, String resourceType, UUID resourceId) {
        var user = users.findById(userId).orElseThrow(EntityNotFoundException::new);
        logs.save(new AuditLog(user, action, resourceType, resourceId));
    }
}
