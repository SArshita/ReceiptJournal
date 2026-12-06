package in.receiptjournal.document;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<FinancialDocument, UUID> {
    List<FinancialDocument> findAllByUser_IdOrderByCreatedAtDesc(UUID userId);
    Optional<FinancialDocument> findByIdAndUser_Id(UUID id, UUID userId);
    boolean existsByUser_IdAndFileHash(UUID userId, String fileHash);
}
