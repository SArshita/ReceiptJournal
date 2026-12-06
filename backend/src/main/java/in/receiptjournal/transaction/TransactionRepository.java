package in.receiptjournal.transaction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<FinancialTransaction, UUID> {
    List<FinancialTransaction> findAllByUser_IdOrderByOccurredAtDesc(UUID userId);
    Optional<FinancialTransaction> findByIdAndUser_Id(UUID id, UUID userId);
}
