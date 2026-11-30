package org.delcom.ifs25053springbootcashflow.adapter.storage;

import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.exception.ValidationException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class FileStorage {
    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp");

    private final Path root;

    public FileStorage(String uploadDir) { this.root = Path.of(uploadDir).toAbsolutePath().normalize(); }

    public Path root() { return root; }

    public String locationUri() { return root.toUri().toString().replaceAll("/*$", "/"); }

    public String store(String originalName, InputStream in) throws DomainException {
        String ext = originalName == null || !originalName.contains(".")
                ? ""
                : originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED.contains(ext)) throw new ValidationException("Format gambar harus png, jpg, jpeg, gif, atau webp");
        String stored = UUID.randomUUID() + "." + ext;
        try {
            Files.createDirectories(root);
            Files.copy(in, root.resolve(stored));
        } catch (IOException e) {
            throw new DomainException("Gagal menyimpan file: " + e.getMessage());
        }
        return stored;
    }
}