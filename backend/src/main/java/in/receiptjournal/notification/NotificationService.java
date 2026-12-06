package in.receiptjournal.notification;

import in.receiptjournal.budget.BudgetService;
import in.receiptjournal.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final BudgetService budgets;
    private final UserRepository users;
    public NotificationService(NotificationRepository notifications, BudgetService budgets, UserRepository users) {
        this.notifications = notifications; this.budgets = budgets; this.users = users;
    }

    @Transactional
    public List<NotificationView> list(UUID userId) {
        budgets.list(userId).forEach(budget -> {
            if (budget.spent().compareTo(budget.amount().multiply(java.math.BigDecimal.valueOf(budget.warningThreshold()))
                    .divide(java.math.BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP)) >= 0) {
                boolean exceeded = budget.spent().compareTo(budget.amount()) >= 0;
                String state = exceeded ? "exceeded" : "threshold";
                String message = exceeded
                        ? "You've spent " + budget.spent().toPlainString() + " against your " + budget.name() + " budget."
                        : "You've reached the gentle spending reminder for your " + budget.name() + " budget.";
                String month = YearMonth.now(ZoneId.of("Asia/Kolkata")).toString();
                createOnce(userId, "budget-" + budget.id() + "-" + month + "-" + state,
                        exceeded ? "Budget reached" : "A gentle budget reminder", message);
            }
        });
        return notifications.findAllByUser_IdAndDismissedAtIsNullOrderByCreatedAtDesc(userId).stream()
                .map(item -> new NotificationView(item.getId(), item.getTitle(), item.getMessage(), item.getCreatedAt(), item.isRead())).toList();
    }

    @Transactional
    public void markRead(UUID userId, UUID id) { owned(userId, id).markRead(); }
    @Transactional
    public void dismiss(UUID userId, UUID id) { owned(userId, id).dismiss(); }
    private NotificationRecord owned(UUID userId, UUID id) {
        return notifications.findByIdAndUser_IdAndDismissedAtIsNull(id, userId).orElseThrow(EntityNotFoundException::new);
    }
    private void createOnce(UUID userId, String fingerprint, String title, String message) {
        String hash = fingerprintHash(fingerprint);
        if (notifications.existsByUser_IdAndFingerprint(userId, hash)) return;
        var user = users.findById(userId).orElseThrow(EntityNotFoundException::new);
        notifications.save(new NotificationRecord(user, title, message, hash));
    }
    private static String fingerprintHash(String value) {
        try { return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException exception) { throw new IllegalStateException("SHA-256 is required to deduplicate notifications.", exception); }
    }
    public record NotificationView(UUID id, String title, String message, Instant createdAt, boolean read) {}
}
