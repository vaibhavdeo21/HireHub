package com.hireflow.security;

import com.hireflow.entity.User;
import com.hireflow.enums.Role;
import com.hireflow.enums.UserStatus;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    @Test
    void generateAndValidateAccessToken() {
        JwtProperties props = new JwtProperties();
        props.setSecret(Base64.getEncoder().encodeToString("hireflow-unit-test-secret-key-256-bits!".getBytes()));
        props.setAccessTokenExpirationMs(60_000L);

        JwtService jwtService = new JwtService(props);
        User user = User.builder()
                .id(42L)
                .email("candidate@hireflow.dev")
                .passwordHash("hash")
                .fullName("Jane Candidate")
                .role(Role.CANDIDATE)
                .status(UserStatus.ACTIVE)
                .build();

        String token = jwtService.generateAccessToken(new UserPrincipal(user));
        assertThat(jwtService.isTokenValid(token)).isTrue();
        assertThat(jwtService.extractSubject(token)).isEqualTo("candidate@hireflow.dev");
        assertThat(jwtService.isTokenValid(token + "tampered")).isFalse();
    }
}
