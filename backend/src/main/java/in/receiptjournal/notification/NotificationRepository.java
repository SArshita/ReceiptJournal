package in.receiptjournal.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<NotificationRecord, UUID> {
    List<NotificationRecord> findAllByUser_IdAndDismissedAtIsNullOrderByCreatedAtDesc(UUID userId);
    Optional<NotificationRecord> findByIdAndUser_IdAndDismissedAtIsNull(UUID id, UUID userId);
    boolean existsByUser_IdAndFingerprint(UUID userId, String fingerprint);
}
