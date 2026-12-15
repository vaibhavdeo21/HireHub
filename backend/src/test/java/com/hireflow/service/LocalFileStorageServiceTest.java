package com.hireflow.service;

import com.hireflow.exception.FileStorageException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalFileStorageServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void storesValidPdfAndRejectsSpoofedOrTraversalInputs() {
        LocalFileStorageService storage = new LocalFileStorageService(tempDir.toString(), 5 * 1024 * 1024L);

        byte[] validPdf = "%PDF-1.4\n%Valid test PDF\n".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile validFile = new MockMultipartFile(
                "file", "../../evil-name.pdf", "application/pdf", validPdf);

        FileStorageService.StoredFile stored = storage.storePdfResume(validFile);
        assertThat(stored.storedFilename()).endsWith(".pdf").doesNotContain("..");
        assertThat(stored.storagePath()).startsWith("resumes/");
        assertThat(storage.loadAsResource(stored.storagePath()).exists()).isTrue();

        // Spoofed extension (HTML claiming to be PDF)
        MockMultipartFile spoofed = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", "<html>not pdf</html>".getBytes(StandardCharsets.UTF_8));
        assertThatThrownBy(() -> storage.storePdfResume(spoofed))
                .isInstanceOf(FileStorageException.class)
                .hasMessageContaining("valid PDF");

        // Wrong content type
        MockMultipartFile wrongType = new MockMultipartFile(
                "file", "resume.txt", "text/plain", validPdf);
        assertThatThrownBy(() -> storage.storePdfResume(wrongType))
                .isInstanceOf(FileStorageException.class);

        // Path traversal on load
        assertThatThrownBy(() -> storage.loadAsResource("../secret.txt"))
                .isInstanceOf(FileStorageException.class);
    }
}
