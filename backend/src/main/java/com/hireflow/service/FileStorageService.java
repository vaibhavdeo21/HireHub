package com.hireflow.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    record StoredFile(String originalFilename, String storedFilename, String storagePath, String contentType, long size) {
    }

    StoredFile storePdfResume(MultipartFile file);

    StoredFile storeImage(MultipartFile file, String folder);

    Resource loadAsResource(String storagePath);

    void deleteQuietly(String storagePath);
}
