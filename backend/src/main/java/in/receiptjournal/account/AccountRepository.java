package in.receiptjournal.account;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {
    List<Account> findAllByUser_IdAndArchivedFalseOrderByCreatedAtAsc(UUID userId);
    Optional<Account> findByIdAndUser_IdAndArchivedFalse(UUID id, UUID userId);
    long countByIdAndUser_Id(UUID id, UUID userId);
}
