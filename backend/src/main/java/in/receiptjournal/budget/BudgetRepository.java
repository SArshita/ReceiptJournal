package in.receiptjournal.budget;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BudgetRepository extends JpaRepository<Budget, UUID> {
    List<Budget> findAllByUser_IdOrderByCreatedAtAsc(UUID userId);
    Optional<Budget> findByIdAndUser_Id(UUID id, UUID userId);
}
