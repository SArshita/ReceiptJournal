package in.receiptjournal.account;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService service;
    public AccountController(AccountService service) { this.service = service; }
    @GetMapping public List<AccountService.AccountView> list(@AuthenticationPrincipal UUID userId) { return service.list(userId); }
    @PostMapping public AccountService.AccountView create(@AuthenticationPrincipal UUID userId, @Valid @RequestBody AccountService.AccountInput input) { return service.create(userId, input); }
    @PutMapping("/{id}") public AccountService.AccountView update(@AuthenticationPrincipal UUID userId, @PathVariable UUID id, @Valid @RequestBody AccountService.AccountUpdate input) { return service.update(userId, id, input); }
    @DeleteMapping("/{id}") public void archive(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) { service.archive(userId, id); }
}
