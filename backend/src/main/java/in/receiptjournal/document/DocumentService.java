package in.receiptjournal.document;

import in.receiptjournal.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class DocumentService {
    private static final long MAX_BYTES = 10L * 1024 * 1024;
    private final DocumentRepository documents;
    private final UserRepository users;
    private final DocumentStorageService storage;
    public DocumentService(DocumentRepository documents, UserRepository users, DocumentStorageService storage) {
        this.documents = documents; this.users = users; this.storage = storage;
    }
    public List<DocumentView> list(UUID userId) {
        return documents.findAllByUser_IdOrderByCreatedAtDesc(userId).stream().map(DocumentService::view).toList();
    }
    @Transactional
    public DocumentView upload(UUID userId, MultipartFile file, String category, String year, String notes, LocalDate expiresOn) {
        if (file == null || file.isEmpty() || file.getSize() > MAX_BYTES)
            throw new IllegalArgumentException("Choose a financial document smaller than 10 MB.");
        if (category == null || !List.of("FORM_16", "FORM_26AS", "AIS", "SALARY_SLIP", "RENT_RECEIPT",
                "INVESTMENT_PROOF", "INSURANCE", "DONATION", "MEDICAL", "LOAN", "TAX_CHALLAN", "OTHER").contains(category))
            throw new IllegalArgumentException("Choose a supported document category.");
        if (year != null && !year.isBlank() && !year.matches("20\\d{2}-\\d{2}"))
            throw new IllegalArgumentException("Use an Indian financial year such as 2025-26.");
        if (notes != null && notes.length() > 1000) throw new IllegalArgumentException("Notes are limited to 1,000 characters.");
        final byte[] bytes;
        try { bytes = file.getBytes(); }
        catch (IOException exception) { throw new IllegalArgumentException("The selected document could not be read.", exception); }
        String extension = validatedType(file.getOriginalFilename(), file.getContentType(), bytes);
        String hash = sha256(bytes);
        if (documents.existsByUser_IdAndFileHash(userId, hash))
            throw new IllegalArgumentException("This document is already in your vault.");
        var user = users.findById(userId).orElseThrow(EntityNotFoundException::new);
        final UUID storageKey;
        try { storageKey = storage.store(bytes, extension); }
        catch (IOException exception) { throw new IllegalStateException("The document could not be stored securely.", exception); }
        try {
            String name = Path.of(file.getOriginalFilename()).getFileName().toString().replaceAll("[\\r\\n\\t]", "_");
            if (name.length() > 255) name = name.substring(name.length() - 255);
            return view(documents.saveAndFlush(new FinancialDocument(user, name, storageKey, mime(extension),
                    bytes.length, hash, category, year == null || year.isBlank() ? null : year, notes, expiresOn)));
        } catch (RuntimeException exception) {
            try { storage.delete(storageKey); } catch (IOException cleanup) { exception.addSuppressed(cleanup); }
            throw exception;
        }
    }
    public DocumentFile download(UUID userId, UUID id) {
        FinancialDocument doc = owned(userId, id);
        Path file = storage.locate(doc.getStorageKey());
        if (!java.nio.file.Files.isRegularFile(file)) throw new EntityNotFoundException();
        return new DocumentFile(doc.getFileName(), doc.getContentType(), file);
    }
    @Transactional
    public void delete(UUID userId, UUID id) {
        FinancialDocument doc = owned(userId, id);
        try { storage.delete(doc.getStorageKey()); }
        catch (IOException exception) { throw new IllegalStateException("The document could not be removed securely.", exception); }
        documents.delete(doc);
    }
    private FinancialDocument owned(UUID userId, UUID id) {
        return documents.findByIdAndUser_Id(id, userId).orElseThrow(EntityNotFoundException::new);
    }
    private static DocumentView view(FinancialDocument d) {
        return new DocumentView(d.getId(), d.getFileName(), d.getContentType(), d.getCategory(), d.getFinancialYear(),
                d.getNotes(), d.getExpiresOn());
    }
    private static String validatedType(String name, String mime, byte[] bytes) {
        if (bytes.length < 12 || name == null || mime == null) throw new IllegalArgumentException("Supported documents are PDF, JPEG, PNG and WebP.");
        String extension = name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        boolean valid = switch (extension) {
            case "jpg", "jpeg" -> mime.equals("image/jpeg") && (bytes[0] & 255) == 255 && (bytes[1] & 255) == 216 && (bytes[2] & 255) == 255;
            case "png" -> mime.equals("image/png") && (bytes[0] & 255) == 137 && bytes[1] == 80 && bytes[2] == 78 && bytes[3] == 71;
            case "webp" -> mime.equals("image/webp") && ascii(bytes, 0, "RIFF") && ascii(bytes, 8, "WEBP");
            case "pdf" -> mime.equals("application/pdf") && ascii(bytes, 0, "%PDF-");
            default -> false;
        };
        if (!valid) throw new IllegalArgumentException("Document extension, file content, or file type is not supported.");
        return extension.equals("jpeg") ? "jpg" : extension;
    }
    private static boolean ascii(byte[] bytes, int start, String expected) {
        return Arrays.equals(Arrays.copyOfRange(bytes, start, start + expected.length()), expected.getBytes(StandardCharsets.US_ASCII));
    }
    private static String mime(String extension) {
        return switch (extension) {
            case "jpg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            case "pdf" -> "application/pdf";
            default -> throw new IllegalStateException("A verified document type was expected.");
        };
    }
    private static String sha256(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (java.security.NoSuchAlgorithmException exception) { throw new IllegalStateException("SHA-256 is required to validate private documents.", exception); }
    }
    public record DocumentView(UUID id, String fileName, String contentType, String category,
                              String financialYear, String notes, LocalDate expiresOn) {}
    public record DocumentFile(String fileName, String contentType, Path path) {}
}
