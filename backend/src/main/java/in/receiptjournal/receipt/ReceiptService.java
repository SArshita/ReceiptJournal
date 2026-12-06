package in.receiptjournal.receipt;

import in.receiptjournal.transaction.FinancialTransaction;
import in.receiptjournal.transaction.TransactionRepository;
import in.receiptjournal.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ReceiptService {
    private static final long MAX_BYTES = 10L * 1024 * 1024;
    private final ReceiptRepository receipts;
    private final UserRepository users;
    private final TransactionRepository transactions;
    private final FileStorageService storage;

    public ReceiptService(ReceiptRepository receipts, UserRepository users, TransactionRepository transactions,
                          FileStorageService storage) {
        this.receipts = receipts; this.users = users; this.transactions = transactions; this.storage = storage;
    }

    public List<ReceiptView> list(UUID userId) {
        return receipts.findAllByUser_IdOrderByPurchasedAtDesc(userId).stream().map(ReceiptService::view).toList();
    }

    @Transactional
    public ReceiptView upload(UUID userId, MultipartFile file, String merchant, BigDecimal amount, Instant purchasedAt) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Choose a receipt photo or PDF first.");
        if (file.getSize() > MAX_BYTES) throw new IllegalArgumentException("Receipt files must be no larger than 10 MB.");
        if (merchant == null || merchant.isBlank() || merchant.length() > 120)
            throw new IllegalArgumentException("Add a merchant name of at most 120 characters.");
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Enter the receipt total amount.");
        if (purchasedAt == null || purchasedAt.isAfter(Instant.now()))
            throw new IllegalArgumentException("Choose a valid purchase date that is not in the future.");
        if (amount.scale() > 2) throw new IllegalArgumentException("Receipt totals support at most two decimal places.");
        final byte[] bytes;
        try { bytes = file.getBytes(); }
        catch (IOException exception) { throw new IllegalArgumentException("The selected receipt could not be read.", exception); }
        String extension = validatedExtension(file.getOriginalFilename(), file.getContentType(), bytes);
        String hash = sha256(bytes);
        if (receipts.existsByUser_IdAndFileHash(userId, hash))
            throw new IllegalArgumentException("This receipt file is already saved in your journal.");
        var user = users.findById(userId).orElseThrow(EntityNotFoundException::new);
        UUID storageKey;
        try { storageKey = storage.store(bytes, extension); }
        catch (IOException exception) { throw new IllegalStateException("The receipt could not be stored securely.", exception); }
        try {
            ReceiptRecord receipt = new ReceiptRecord(user, safeDisplayName(file.getOriginalFilename()), storageKey,
                    contentType(extension), bytes.length, hash, merchant.trim(), amount.setScale(2, RoundingMode.UNNECESSARY), purchasedAt);
            return view(receipts.saveAndFlush(receipt));
        } catch (RuntimeException exception) {
            try { storage.delete(storageKey); }
            catch (IOException cleanupError) { exception.addSuppressed(cleanupError); }
            throw exception;
        }
    }

    public ReceiptFile download(UUID userId, UUID id) {
        ReceiptRecord receipt = owned(userId, id);
        var path = storage.locate(receipt.getStorageKey());
        if (!java.nio.file.Files.isRegularFile(path)) throw new EntityNotFoundException();
        return new ReceiptFile(receipt.getFileName(), receipt.getContentType(), path);
    }

    @Transactional
    public void link(UUID userId, UUID receiptId, UUID transactionId) {
        ReceiptRecord receipt = owned(userId, receiptId);
        FinancialTransaction transaction = transactions.findByIdAndUser_Id(transactionId, userId)
                .orElseThrow(EntityNotFoundException::new);
        receipt.link(transaction);
    }

    @Transactional
    public void unlink(UUID userId, UUID receiptId) { owned(userId, receiptId).link(null); }

    @Transactional
    public void delete(UUID userId, UUID id) {
        ReceiptRecord receipt = owned(userId, id);
        try { storage.delete(receipt.getStorageKey()); }
        catch (IOException exception) { throw new IllegalStateException("The receipt file could not be removed securely.", exception); }
        receipts.delete(receipt);
    }

    private ReceiptRecord owned(UUID userId, UUID id) {
        return receipts.findByIdAndUser_Id(id, userId).orElseThrow(EntityNotFoundException::new);
    }

    private static String validatedExtension(String originalName, String mimeType, byte[] bytes) {
        if (bytes.length < 12 || originalName == null || mimeType == null)
            throw new IllegalArgumentException("Choose a valid JPEG, PNG, WebP or PDF receipt.");
        String extension = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        boolean valid = switch (extension) {
            case "jpg", "jpeg" -> mimeType.equals("image/jpeg") && isJpeg(bytes);
            case "png" -> mimeType.equals("image/png") && isPng(bytes);
            case "webp" -> mimeType.equals("image/webp") && isWebp(bytes);
            case "pdf" -> mimeType.equals("application/pdf") && isPdf(bytes);
            default -> false;
        };
        if (!valid) throw new IllegalArgumentException("Receipt extension, file content, or file type is not supported.");
        return extension.equals("jpeg") ? "jpg" : extension;
    }
    private static boolean isJpeg(byte[] b) { return (b[0] & 255) == 255 && (b[1] & 255) == 216 && (b[2] & 255) == 255; }
    private static boolean isPng(byte[] b) { return (b[0] & 255) == 137 && b[1] == 80 && b[2] == 78 && b[3] == 71 && b[4] == 13 && b[5] == 10 && b[6] == 26 && b[7] == 10; }
    private static boolean isWebp(byte[] b) { return ascii(b, 0, "RIFF") && ascii(b, 8, "WEBP"); }
    private static boolean isPdf(byte[] b) { return ascii(b, 0, "%PDF-"); }
    private static boolean ascii(byte[] bytes, int offset, String expected) {
        return Arrays.equals(Arrays.copyOfRange(bytes, offset, offset + expected.length()), expected.getBytes(StandardCharsets.US_ASCII));
    }
    private static String contentType(String extension) {
        return switch (extension) {
            case "jpg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            case "pdf" -> "application/pdf";
            default -> throw new IllegalStateException("A verified receipt type was expected.");
        };
    }
    private static String safeDisplayName(String fileName) {
        String leaf = java.nio.file.Path.of(fileName).getFileName().toString().replaceAll("[\\r\\n\\t]", "_");
        return leaf.length() <= 255 ? leaf : leaf.substring(leaf.length() - 255);
    }
    private static String sha256(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (java.security.NoSuchAlgorithmException exception) { throw new IllegalStateException("SHA-256 is required to validate private receipts.", exception); }
    }
    private static ReceiptView view(ReceiptRecord r) {
        return new ReceiptView(r.getId(), r.getFileName(), r.getMerchant(), r.getAmount(), r.getPurchasedAt(), r.getContentType(), r.getTransaction() != null);
    }
    public record ReceiptView(UUID id, String fileName, String merchant, BigDecimal amount, Instant purchasedAt,
                              String contentType, boolean linked) {}
    public record ReceiptFile(String fileName, String contentType, java.nio.file.Path path) {}
}
