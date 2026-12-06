package in.receiptjournal.goal;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/goals")
public class GoalController {
    private final GoalService service;
    public GoalController(GoalService service) { this.service = service; }
    @GetMapping public List<GoalService.GoalView> list(@AuthenticationPrincipal UUID userId) { return service.list(userId); }
    @PostMapping public GoalService.GoalView create(@AuthenticationPrincipal UUID userId, @Valid @RequestBody GoalService.GoalInput input) { return service.create(userId, input); }
    @PutMapping("/{id}") public GoalService.GoalView update(@AuthenticationPrincipal UUID userId, @PathVariable UUID id, @Valid @RequestBody GoalService.GoalUpdate input) { return service.update(userId, id, input); }
    @PostMapping("/{id}/contributions") public GoalService.GoalView adjust(@AuthenticationPrincipal UUID userId, @PathVariable UUID id, @Valid @RequestBody GoalService.ContributionInput input) { return service.adjust(userId, id, input); }
    @GetMapping("/{id}/contributions") public List<GoalService.ContributionView> history(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) { return service.history(userId, id); }
    @DeleteMapping("/{id}") public void archive(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) { service.archive(userId, id); }
}
