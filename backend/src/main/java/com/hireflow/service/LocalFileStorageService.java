package com.hireflow.service;

import com.hireflow.exception.FileStorageException;
import com.hireflow.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class LocalFileStorageService implements FileStorageService {

    private static final long MAX_IMAGE_BYTES = 2 * 1024 * 1024L;
    private static final Set<String> ALLOWED_IMAGE_FOLDERS = Set.of("avatars", "logos");

    private final Path rootLocation;
    private final long maxResumeSizeBytes;

    public LocalFileStorageService(
            @Value("${app.storage.upload-dir:./uploads}") String uploadDir,
            @Value("${app.storage.max-resume-size-bytes:5242880}") long maxResumeSizeBytes) {
        this.rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.maxResumeSizeBytes = maxResumeSizeBytes;
        try {
            Files.createDirectories(this.rootLocation);
        } catch (IOException ex) {
            throw new FileStorageException("Could not initialize upload directory.", ex);
        }
    }

    @Override
    public StoredFile storePdfResume(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Resume file must not be empty.");
        }
        if (file.getSize() > maxResumeSizeBytes) {
            throw new FileStorageException("Resume exceeds maximum allowed size of "
                    + (maxResumeSizeBytes / (1024 * 1024)) + " MB.");
        }

        String originalName = sanitizeFilename(file.getOriginalFilename(), "resume.pdf");
        if (!originalName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new FileStorageException("Only PDF resume files (.pdf) are allowed.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.equalsIgnoreCase("application/pdf")) {
            throw new FileStorageException("Invalid content type. Only application/pdf is allowed.");
        }

        verifyPdfMagicBytes(file);

        String storedName = UUID.randomUUID() + ".pdf";
        return persistFile(file, "resumes", storedName, originalName, "application/pdf");
    }

    @Override
    public StoredFile storeImage(MultipartFile file, String folder) {
        if (!ALLOWED_IMAGE_FOLDERS.contains(folder)) {
            throw new FileStorageException("Invalid target image folder.");
        }
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Image file must not be empty.");
        }
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw new FileStorageException("Image exceeds maximum allowed size of 2 MB.");
        }

        String originalName = sanitizeFilename(file.getOriginalFilename(), "image.png");
        String ext = detectImageExtension(file);
        String contentType = switch (ext) {
            case ".png" -> "image/png";
            case ".jpg" -> "image/jpeg";
            case ".webp" -> "image/webp";
            default -> throw new FileStorageException("Unsupported image format.");
        };

        String storedName = UUID.randomUUID() + ext;
        return persistFile(file, folder, storedName, originalName, contentType);
    }

    @Override
    public Resource loadAsResource(String storagePath) {
        try {
            Path resolved = resolveSafely(storagePath);
            if (!Files.exists(resolved) || !Files.isReadable(resolved)) {
                throw new ResourceNotFoundException("Requested file could not be found.");
            }
            Resource resource = new UrlResource(resolved.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Requested file could not be read.");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new FileStorageException("Invalid file path.", ex);
        }
    }

    @Override
    public void deleteQuietly(String storagePath) {
        if (storagePath == null || storagePath.isBlank()) {
            return;
        }
        try {
            Path resolved = resolveSafely(storagePath);
            Files.deleteIfExists(resolved);
        } catch (Exception ignored) {
        }
    }

    private StoredFile persistFile(
            MultipartFile file, String folder, String storedName, String originalName, String contentType) {
        try {
            Path dir = resolveSafely(folder);
            Files.createDirectories(dir);
            Path target = dir.resolve(storedName).normalize();
            if (!target.startsWith(rootLocation)) {
                throw new FileStorageException("Invalid storage path.");
            }
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            String relativePath = folder + "/" + storedName;
            return new StoredFile(originalName, storedName, relativePath, contentType, file.getSize());
        } catch (IOException ex) {
            throw new FileStorageException("Failed to store uploaded file.", ex);
        }
    }

    private Path resolveSafely(String relativePath) {
        if (relativePath == null || relativePath.isBlank() || relativePath.contains("..")) {
            throw new FileStorageException("Invalid file path.");
        }
        Path resolved = rootLocation.resolve(relativePath).normalize();
        if (!resolved.startsWith(rootLocation)) {
            throw new FileStorageException("Path traversal attempt detected.");
        }
        return resolved;
    }

    private String sanitizeFilename(String rawName, String fallback) {
        String cleaned = StringUtils.cleanPath(rawName == null ? fallback : rawName);
        int lastSlash = Math.max(cleaned.lastIndexOf('/'), cleaned.lastIndexOf('\\'));
        if (lastSlash >= 0) {
            cleaned = cleaned.substring(lastSlash + 1);
        }
        cleaned = cleaned.replaceAll("[^a-zA-Z0-9._-]", "_");
        return cleaned.isBlank() ? fallback : cleaned;
    }

    private void verifyPdfMagicBytes(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            byte[] header = in.readNBytes(5);
            if (header.length < 5
                    || header[0] != '%'
                    || header[1] != 'P'
                    || header[2] != 'D'
                    || header[3] != 'F'
                    || header[4] != '-') {
                throw new FileStorageException("Uploaded file is not a valid PDF document.");
            }
        } catch (IOException ex) {
            throw new FileStorageException("Could not inspect uploaded file.", ex);
        }
    }

    private String detectImageExtension(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            byte[] header = in.readNBytes(12);
            if (header.length >= 8
                    && (header[0] & 0xFF) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G') {
                return ".png";
            }
            if (header.length >= 3
                    && (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF) {
                return ".jpg";
            }
            if (header.length >= 12
                    && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                    && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P') {
                return ".webp";
            }
            throw new FileStorageException("Only PNG, JPEG, or WebP images are allowed.");
        } catch (IOException ex) {
            throw new FileStorageException("Could not inspect uploaded image.", ex);
        }
    }
}
