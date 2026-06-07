package com.campus.campuspetsys.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
public class FileUploadUtil {
    private static final Map<String, String> IMAGE_EXTENSIONS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "image/gif", ".gif"
    );
    private static final Set<String> ALLOWED_MODULES = Set.of("animal", "moment", "avatar", "common");

    @Value("${file.upload.path}")
    private String uploadPath;

    public String upload(MultipartFile file, String subDir) throws IOException {
        String safeSubDir = normalizeSubDir(subDir);
        String extension = resolveImageExtension(file);

        Path root = Paths.get(uploadPath).toAbsolutePath().normalize();
        Path dir = root.resolve(safeSubDir).normalize();
        if (!dir.startsWith(root)) {
            throw new IllegalArgumentException("Invalid upload directory");
        }
        Files.createDirectories(dir);

        String newFileName = UUID.randomUUID() + extension;
        Path filePath = dir.resolve(newFileName).normalize();
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        }
        return "/uploads/" + safeSubDir + "/" + newFileName;
    }

    public String calculateSha256(MultipartFile file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(file.getBytes());
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm is not available", e);
        }
    }

    private String normalizeSubDir(String subDir) {
        String value = subDir == null || subDir.isBlank() ? "common" : subDir.trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_MODULES.contains(value)) {
            throw new IllegalArgumentException("Unsupported upload module: " + subDir);
        }
        return value;
    }

    private String resolveImageExtension(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null) {
            throw new IllegalArgumentException("File content type is required");
        }
        String extension = IMAGE_EXTENSIONS.get(contentType.toLowerCase(Locale.ROOT));
        if (extension == null) {
            throw new IllegalArgumentException("Only jpg, png, webp and gif images are supported");
        }
        return extension;
    }
}
