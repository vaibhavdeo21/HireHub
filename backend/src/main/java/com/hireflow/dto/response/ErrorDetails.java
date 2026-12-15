package com.hireflow.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorDetails(
        int status,
        String errorCode,
        String path,
        Map<String, String> fieldErrors
) {
}
