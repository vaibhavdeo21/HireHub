package com.hireflow.controller;

import com.hireflow.exception.ForbiddenOperationException;
import com.hireflow.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

/**
 * Serves public profile avatars and company logos only.
 * Resumes are strictly excluded and served solely via authorized /api/v1/resumes/{id}/download.
 */
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private static final Set<String> PUBLIC_IMAGE_FOLDERS = Set.of("avatars", "logos");

    private final FileStorageService fileStorageService;

    @GetMapping("/{folder}/{filename}")
    public ResponseEntity<Resource> servePublicImage(
            @PathVariable String folder,
            @PathVariable String filename) {
        if (!PUBLIC_IMAGE_FOLDERS.contains(folder) || filename.contains("..")) {
            throw new ForbiddenOperationException("Access to requested folder is not permitted.");
        }
        Resource resource = fileStorageService.loadAsResource(folder + "/" + filename);
        MediaType mediaType = MediaType.IMAGE_PNG;
        String lower = filename.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            mediaType = MediaType.IMAGE_JPEG;
        } else if (lower.endsWith(".webp")) {
            mediaType = MediaType.parseMediaType("image/webp");
        }
        return ResponseEntity.ok().contentType(mediaType).body(resource);
    }
}
