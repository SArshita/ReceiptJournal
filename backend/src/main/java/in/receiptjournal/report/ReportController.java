package in.receiptjournal.report;

import in.receiptjournal.transaction.TransactionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");
    private final TransactionService transactions;
    public ReportController(TransactionService transactions) { this.transactions = transactions; }

    @GetMapping(value = "/transactions.csv", produces = "text/csv")
    public ResponseEntity<byte[]> transactions(@AuthenticationPrincipal UUID userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        if (from != null && to != null && to.isBefore(from))
            throw new IllegalArgumentException("The report end date must be on or after its start date.");
        Instant start = from == null ? null : from.atStartOfDay(INDIA).toInstant();
        Instant end = to == null ? null : to.plusDays(1).atStartOfDay(INDIA).toInstant();
        StringBuilder csv = new StringBuilder("\uFEFFDate,Type,Title,Category,Merchant,Account,Currency,Amount\r\n");
        transactions.list(userId).stream()
                .filter(row -> start == null || !row.occurredAt().isBefore(start))
                .filter(row -> end == null || row.occurredAt().isBefore(end))
                .forEach(row -> csv.append(cell(row.occurredAt().toString())).append(',')
                        .append(cell(row.type())).append(',').append(cell(row.title())).append(',')
                        .append(cell(row.categoryName())).append(',').append(cell(row.merchantName())).append(',')
                        .append(cell(row.accountName())).append(',').append(cell(row.currency())).append(',')
                        .append(cell(row.amount().toPlainString())).append("\r\n"));
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("receipt-journal-transactions.csv", StandardCharsets.UTF_8).build().toString())
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static String cell(String value) {
        if (value == null) return "\"\"";
        String safe = value.replace("\r", " ").replace("\n", " ");
        if (!safe.isEmpty() && "=+-@".indexOf(safe.charAt(0)) >= 0) safe = "'" + safe;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
