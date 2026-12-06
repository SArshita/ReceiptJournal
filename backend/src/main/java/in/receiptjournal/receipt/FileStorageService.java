package in.receiptjournal.receipt;

import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;

public interface FileStorageService {
    UUID store(byte[] content, String extension) throws IOException;
    Path locate(UUID key);
    void delete(UUID key) throws IOException;
}
