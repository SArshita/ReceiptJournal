package in.receiptjournal.category;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    List<Category> findAllByUser_IdAndArchivedFalseOrderByTypeAscNameAsc(UUID userId);
    Optional<Category> findByIdAndUser_IdAndArchivedFalse(UUID id, UUID userId);
}
