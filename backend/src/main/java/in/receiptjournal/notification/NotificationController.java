package in.receiptjournal.notification;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService service;
    public NotificationController(NotificationService service) { this.service = service; }
    @GetMapping public List<NotificationService.NotificationView> list(@AuthenticationPrincipal UUID userId) { return service.list(userId); }
    @PatchMapping("/{id}/read") public void markRead(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) { service.markRead(userId, id); }
    @DeleteMapping("/{id}") public void dismiss(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) { service.dismiss(userId, id); }
}
