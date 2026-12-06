package in.receiptjournal.document;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Service
public class LocalDocumentStorageService implements DocumentStorageService {
    private final Path directory;
    public LocalDocumentStorageService(@Value("${app.storage.documents-dir:./data/documents}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }
    @Override public UUID store(byte[] content, String extension) throws IOException {
        Files.createDirectories(directory);
        UUID key = UUID.randomUUID();
        Files.write(resolve(key, extension), content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        return key;
    }
    @Override public Path locate(UUID key) { return resolve(key, null); }
    @Override public void delete(UUID key) throws IOException {
        try (var files = Files.list(directory)) {
            for (Path file : files.filter(path -> path.getFileName().toString().startsWith(key + ".")).toList()) Files.deleteIfExists(file);
        } catch (java.nio.file.NoSuchFileException ignored) {
        }
    }
    private Path resolve(UUID key, String extension) {
        Path path = directory.resolve(key + (extension == null ? "" : "." + extension)).normalize();
        if (!path.getParent().equals(directory)) throw new IllegalArgumentException("Invalid private document key.");
        return path;
    }
}
