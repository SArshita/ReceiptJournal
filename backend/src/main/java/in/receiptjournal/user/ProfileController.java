package in.receiptjournal.user;

import in.receiptjournal.auth.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final AuthService auth;
    public ProfileController(AuthService auth) { this.auth = auth; }
    @GetMapping public AuthService.UserView get(@AuthenticationPrincipal UUID userId) { return auth.user(userId); }
    @PatchMapping public AuthService.UserView update(@AuthenticationPrincipal UUID userId, @Valid @RequestBody ProfileInput input) { return auth.changeProfile(userId, input.name()); }
    public record ProfileInput(@NotBlank @Size(min = 2, max = 100) String name) {}
}
