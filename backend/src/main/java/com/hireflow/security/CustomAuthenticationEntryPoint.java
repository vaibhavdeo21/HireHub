package com.hireflow.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hireflow.dto.response.ApiResponse;
import com.hireflow.dto.response.ErrorDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ApiResponse<ErrorDetails> body = ApiResponse.error(
                "Authentication required. Please log in with a valid token.",
                new ErrorDetails(HttpStatus.UNAUTHORIZED.value(), "UNAUTHORIZED", request.getRequestURI(), Map.of())
        );
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
