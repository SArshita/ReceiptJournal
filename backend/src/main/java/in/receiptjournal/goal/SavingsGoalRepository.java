package in.receiptjournal.goal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, UUID> {
    List<SavingsGoal> findAllByUser_IdAndArchivedFalseOrderByCreatedAtAsc(UUID userId);
    Optional<SavingsGoal> findByIdAndUser_IdAndArchivedFalse(UUID id, UUID userId);
}
