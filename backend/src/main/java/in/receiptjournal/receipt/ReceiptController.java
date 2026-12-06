package in.receiptjournal.receipt;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import org.springframework.core.io.FileSystemResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/receipts")
public class ReceiptController {
    private final ReceiptService service;
    public ReceiptController(ReceiptService service) { this.service = service; }
    @GetMapping public List<ReceiptService.ReceiptView> list(@AuthenticationPrincipal UUID userId) { return service.list(userId); }
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ReceiptService.ReceiptView upload(@AuthenticationPrincipal UUID userId, @RequestPart("file") MultipartFile file,
                                              @RequestParam String merchant,
                                              @RequestParam @DecimalMin(value = "0.01") @Digits(integer = 16, fraction = 2) BigDecimal amount,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant purchasedAt) {
        return service.upload(userId, file, merchant, amount, purchasedAt);
    }
    @GetMapping("/{id}/file")
    public ResponseEntity<FileSystemResource> download(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) {
        ReceiptService.ReceiptFile file = service.download(userId, id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.fileName(), StandardCharsets.UTF_8).build().toString())
                .body(new FileSystemResource(file.path()));
    }
    @PutMapping("/{id}/transaction/{transactionId}")
    public void link(@AuthenticationPrincipal UUID userId, @PathVariable UUID id, @PathVariable UUID transactionId) { service.link(userId, id, transactionId); }
    @DeleteMapping("/{id}/transaction")
    public void unlink(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) { service.unlink(userId, id); }
    @DeleteMapping("/{id}") public void delete(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) { service.delete(userId, id); }
}
