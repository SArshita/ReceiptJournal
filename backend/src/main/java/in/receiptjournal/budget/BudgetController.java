package in.receiptjournal.budget;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {
    private final BudgetService service;
    public BudgetController(BudgetService service) { this.service = service; }
    @GetMapping public List<BudgetService.BudgetView> list(@AuthenticationPrincipal UUID userId) { return service.list(userId); }
    @PostMapping public BudgetService.BudgetView create(@AuthenticationPrincipal UUID userId, @Valid @RequestBody BudgetService.BudgetInput input) { return service.create(userId, input); }
    @PutMapping("/{id}") public BudgetService.BudgetView update(@AuthenticationPrincipal UUID userId, @PathVariable UUID id, @Valid @RequestBody BudgetService.BudgetInput input) { return service.update(userId, id, input); }
    @DeleteMapping("/{id}") public void delete(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) { service.delete(userId, id); }
}
