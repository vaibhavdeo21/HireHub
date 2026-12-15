package com.hireflow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecruiterNoteRequest(
        @NotBlank(message = "Note text is required")
        @Size(max = 3000)
        String noteText
) {
}
