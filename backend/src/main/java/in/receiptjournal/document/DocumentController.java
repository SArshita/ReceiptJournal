package in.receiptjournal.document;

import org.springframework.core.io.FileSystemResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService service;
    public DocumentController(DocumentService service) { this.service = service; }
    @GetMapping public List<DocumentService.DocumentView> list(@AuthenticationPrincipal UUID userId) { return service.list(userId); }
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentService.DocumentView upload(@AuthenticationPrincipal UUID userId, @RequestPart("file") MultipartFile file,
                                                @RequestParam String category, @RequestParam(required = false) String financialYear,
                                                @RequestParam(required = false) String notes,
                                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiresOn) {
        return service.upload(userId, file, category, financialYear, notes, expiresOn);
    }
    @GetMapping("/{id}/file")
    public ResponseEntity<FileSystemResource> download(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) {
        var file = service.download(userId, id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.fileName(), StandardCharsets.UTF_8).build().toString())
                .body(new FileSystemResource(file.path()));
    }
    @DeleteMapping("/{id}") public void delete(@AuthenticationPrincipal UUID userId, @PathVariable UUID id) { service.delete(userId, id); }
}
