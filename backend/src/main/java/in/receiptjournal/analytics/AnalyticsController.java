package in.receiptjournal.analytics;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import java.time.YearMonth;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final AnalyticsService service;
    public AnalyticsController(AnalyticsService service) { this.service = service; }
    @GetMapping("/overview")
    public AnalyticsService.Overview overview(@AuthenticationPrincipal UUID userId,
                                               @RequestParam(required = false) String month) {
        YearMonth selected = month == null ? YearMonth.now(java.time.ZoneId.of("Asia/Kolkata")) : parseMonth(month);
        return service.overview(userId, selected);
    }

    private static YearMonth parseMonth(String value) {
        try { return YearMonth.parse(value); }
        catch (java.time.format.DateTimeParseException exception) {
            throw new IllegalArgumentException("Select a month in YYYY-MM format.");
        }
    }
}
