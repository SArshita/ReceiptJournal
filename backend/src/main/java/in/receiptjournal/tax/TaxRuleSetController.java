package in.receiptjournal.tax;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/tax")
public class TaxRuleSetController {
    @GetMapping("/rule-set")
    public RuleSetStatus ruleSet(@AuthenticationPrincipal UUID userId) {
        LocalDate today = LocalDate.now();
        int financialYearStart = today.getMonthValue() >= 4 ? today.getYear() : today.getYear() - 1;
        int assessmentYearStart = financialYearStart + 1;
        return new RuleSetStatus(financialYearStart + "-" + String.format("%02d", (financialYearStart + 1) % 100),
                assessmentYearStart + "-" + String.format("%02d", (assessmentYearStart + 1) % 100),
                "UNVERIFIED", false,
                "https://www.incometax.gov.in/iec/foportal/",
                "No tax rates or deductions are asserted until the applicable official rules are verified.");
    }

    public record RuleSetStatus(String financialYear, String assessmentYear, String status,
                                boolean estimatesEnabled, String officialSource, String notice) {}
}
