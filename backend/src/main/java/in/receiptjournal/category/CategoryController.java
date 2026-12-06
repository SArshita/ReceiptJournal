package in.receiptjournal.category;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService service;
    public CategoryController(CategoryService service) { this.service = service; }
    @GetMapping public List<CategoryService.CategoryView> list(@AuthenticationPrincipal UUID userId) { return service.list(userId); }
    @PostMapping public CategoryService.CategoryView create(@AuthenticationPrincipal UUID userId, @Valid @RequestBody CategoryService.CategoryInput input) { return service.create(userId, input); }
    @PutMapping("/{id}") public CategoryService.CategoryView update(@AuthenticationPrincipal UUID userId, @PathVariable UUID id, @Valid @RequestBody CategoryService.CategoryInput input) { return service.update(userId, id, input); }
    @DeleteMapping("/{id}") public void archive(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) { service.archive(userId, id); }
}
