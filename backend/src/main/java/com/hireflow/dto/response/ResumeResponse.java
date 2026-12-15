package com.hireflow.dto.response;

import com.hireflow.entity.Resume;

import java.time.Instant;

public record ResumeResponse(
        Long id,
        String originalFilename,
        String contentType,
        Long fileSize,
        boolean isDefault,
        Instant uploadedAt
) {
    public static ResumeResponse from(Resume r) {
        return new ResumeResponse(
                r.getId(),
                r.getOriginalFilename(),
                r.getContentType(),
                r.getFileSize(),
                r.isDefault(),
                r.getUploadedAt()
        );
    }
}
