package in.receiptjournal.transaction;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService service;
    public TransactionController(TransactionService service) { this.service = service; }
    @GetMapping public List<TransactionService.TransactionView> list(@AuthenticationPrincipal UUID userId) { return service.list(userId); }
    @PostMapping public TransactionService.TransactionView create(@AuthenticationPrincipal UUID userId, @Valid @RequestBody TransactionService.TransactionInput input) { return service.create(userId, input); }
    @PutMapping("/{id}") public TransactionService.TransactionView update(@AuthenticationPrincipal UUID userId, @PathVariable UUID id, @Valid @RequestBody TransactionService.TransactionInput input) { return service.update(userId, id, input); }
    @DeleteMapping("/{id}") public void delete(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) { service.delete(userId, id); }
}
