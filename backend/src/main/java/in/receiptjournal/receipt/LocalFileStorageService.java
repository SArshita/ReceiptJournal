package in.receiptjournal.receipt;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Service
public class LocalFileStorageService implements FileStorageService {
    private final Path directory;

    public LocalFileStorageService(@Value("${app.storage.local-dir}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    @Override
    public UUID store(byte[] content, String extension) throws IOException {
        Files.createDirectories(directory);
        UUID key = UUID.randomUUID();
        Path target = resolve(key, extension);
        Files.write(target, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        return key;
    }

    @Override
    public Path locate(UUID key) {
        return resolve(key, null);
    }

    @Override
    public void delete(UUID key) throws IOException {
        try (var files = Files.list(directory)) {
            for (Path file : files.filter(path -> path.getFileName().toString().startsWith(key.toString() + ".")).toList()) {
                Files.deleteIfExists(file);
            }
        } catch (java.nio.file.NoSuchFileException ignored) {
        }
    }

    private Path resolve(UUID key, String extension) {
        String fileName = key + (extension == null ? "" : "." + extension);
        Path resolved = directory.resolve(fileName).normalize();
        if (!resolved.getParent().equals(directory)) throw new IllegalArgumentException("Invalid private file key.");
        return resolved;
    }
}
