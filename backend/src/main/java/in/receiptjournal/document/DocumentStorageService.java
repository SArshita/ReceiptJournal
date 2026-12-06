package in.receiptjournal.document;

import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;

public interface DocumentStorageService {
    UUID store(byte[] content, String extension) throws IOException;
    Path locate(UUID key);
    void delete(UUID key) throws IOException;
}
