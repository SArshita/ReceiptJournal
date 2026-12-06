package in.receiptjournal.receipt;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReceiptRepository extends JpaRepository<ReceiptRecord, UUID> {
    List<ReceiptRecord> findAllByUser_IdOrderByPurchasedAtDesc(UUID userId);
    Optional<ReceiptRecord> findByIdAndUser_Id(UUID id, UUID userId);
    boolean existsByUser_IdAndFileHash(UUID userId, String fileHash);
}
