package in.receiptjournal.category;

import in.receiptjournal.user.AppUser;
import in.receiptjournal.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CategoryService {
    private final CategoryRepository categories;
    private final UserRepository users;
    public CategoryService(CategoryRepository categories, UserRepository users) { this.categories = categories; this.users = users; }
    public List<CategoryView> list(UUID userId) {
        return categories.findAllByUser_IdAndArchivedFalseOrderByTypeAscNameAsc(userId).stream().map(CategoryService::view).toList();
    }
    @Transactional
    public CategoryView create(UUID userId, @Valid CategoryInput input) {
        AppUser user = users.findById(userId).orElseThrow(EntityNotFoundException::new);
        return view(categories.save(new Category(user, input.name().trim(), input.type(), input.color())));
    }
    @Transactional
    public CategoryView update(UUID userId, UUID id, @Valid CategoryInput input) {
        Category category = owned(userId, id);
        category.update(input.name().trim(), input.type(), input.color());
        return view(category);
    }
    @Transactional
    public void archive(UUID userId, UUID id) { owned(userId, id).archive(); }
    public Category owned(UUID userId, UUID id) {
        return categories.findByIdAndUser_IdAndArchivedFalse(id, userId).orElseThrow(EntityNotFoundException::new);
    }
    private static CategoryView view(Category c) { return new CategoryView(c.getId(), c.getName(), c.getType(), c.getColor()); }
    public record CategoryInput(@NotBlank @Size(max = 80) String name,
                                @Pattern(regexp = "INCOME|EXPENSE") String type,
                                @Pattern(regexp = "#[0-9A-Fa-f]{6}") String color) {}
    public record CategoryView(UUID id, String name, String type, String color) {}
}
