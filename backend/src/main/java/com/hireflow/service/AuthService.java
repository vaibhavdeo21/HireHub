package com.hireflow.service;

import com.hireflow.dto.request.LoginRequest;
import com.hireflow.dto.request.LogoutRequest;
import com.hireflow.dto.request.RefreshTokenRequest;
import com.hireflow.dto.request.RegisterRequest;
import com.hireflow.dto.response.AuthResponse;
import com.hireflow.dto.response.UserSummaryResponse;
import com.hireflow.entity.*;
import com.hireflow.enums.Role;
import com.hireflow.enums.UserStatus;
import com.hireflow.enums.VerificationStatus;
import com.hireflow.exception.ConflictException;
import com.hireflow.exception.ForbiddenOperationException;
import com.hireflow.exception.ResourceNotFoundException;
import com.hireflow.exception.UnauthorizedException;
import com.hireflow.repository.*;
import com.hireflow.security.JwtProperties;
import com.hireflow.security.JwtService;
import com.hireflow.security.UserPrincipal;
import com.hireflow.util.SlugUtil;
import com.hireflow.util.TokenHashUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final CompanyRepository companyRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final AuditLogService auditLogService;

    @Transactional
    public AuthResponse register(RegisterRequest request, String clientIp) {
        if (request.role() != Role.CANDIDATE && request.role() != Role.RECRUITER) {
            throw new ForbiddenOperationException(
                    "Public registration is only permitted for CANDIDATE or RECRUITER accounts.");
        }

        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists.");
        }

        User user = User.builder()
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName().trim())
                .phone(request.phone() != null ? request.phone().trim() : null)
                .role(request.role())
                .status(UserStatus.ACTIVE)
                .lastLoginAt(Instant.now())
                .build();
        user = userRepository.save(user);

        if (request.role() == Role.CANDIDATE) {
            CandidateProfile profile = CandidateProfile.builder()
                    .user(user)
                    .openToWork(true)
                    .build();
            candidateProfileRepository.save(profile);
        } else {
            Company company = null;
            if (request.companyName() != null && !request.companyName().isBlank()) {
                company = createInitialCompany(request.companyName().trim());
            }
            RecruiterProfile recruiterProfile = RecruiterProfile.builder()
                    .user(user)
                    .company(company)
                    .jobTitle(request.jobTitle() != null ? request.jobTitle().trim() : null)
                    .companyAdmin(true)
                    .build();
            recruiterProfileRepository.save(recruiterProfile);
        }

        auditLogService.record(user, "USER_REGISTERED", "User", user.getId(), clientIp,
                "{\"role\":\"" + user.getRole().name() + "\"}");

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request, String clientIp) {
        String normalizedEmail = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        auditLogService.record(user, "USER_LOGIN", "User", user.getId(), clientIp, null);

        return issueTokens(user);
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public AuthResponse refresh(RefreshTokenRequest request, String clientIp) {
        String tokenHash = TokenHashUtil.sha256Hex(request.refreshToken());
        RefreshToken existing = refreshTokenRepository.findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token."));

        User user = existing.getUser();
        if (existing.isRevoked()) {
            // Token reuse detection: revoke all active sessions for the user
            refreshTokenRepository.revokeAllActiveByUserId(user.getId());
            auditLogService.record(user, "REFRESH_TOKEN_REUSE_DETECTED", "RefreshToken", existing.getId(), clientIp, null);
            throw new UnauthorizedException("Refresh token has been revoked. Please log in again.");
        }

        if (existing.getExpiresAt().isBefore(Instant.now())) {
            existing.setRevoked(true);
            refreshTokenRepository.save(existing);
            throw new UnauthorizedException("Refresh token has expired. Please log in again.");
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UnauthorizedException("User account is not active.");
        }

        String newRawRefresh = TokenHashUtil.generateOpaqueToken();
        RefreshToken replacement = RefreshToken.builder()
                .user(user)
                .tokenHash(TokenHashUtil.sha256Hex(newRawRefresh))
                .expiresAt(Instant.now().plusMillis(jwtProperties.getRefreshTokenExpirationMs()))
                .revoked(false)
                .build();
        replacement = refreshTokenRepository.save(replacement);

        existing.setRevoked(true);
        existing.setReplacedByTokenId(replacement.getId());
        refreshTokenRepository.save(existing);

        String accessToken = jwtService.generateAccessToken(new UserPrincipal(user));
        return new AuthResponse(
                accessToken,
                newRawRefresh,
                "Bearer",
                jwtProperties.getAccessTokenExpirationMs() / 1000L,
                UserSummaryResponse.from(user)
        );
    }

    @Transactional
    public void logout(LogoutRequest request, UserPrincipal currentUser, String clientIp) {
        User actor = null;
        if (request != null && request.refreshToken() != null && !request.refreshToken().isBlank()) {
            String hash = TokenHashUtil.sha256Hex(request.refreshToken());
            refreshTokenRepository.findByTokenHash(hash).ifPresent(token -> {
                token.setRevoked(true);
                refreshTokenRepository.save(token);
            });
        }

        if (currentUser != null) {
            refreshTokenRepository.revokeAllActiveByUserId(currentUser.getId());
            actor = userRepository.findById(currentUser.getId()).orElse(null);
        }

        if (actor != null) {
            auditLogService.record(actor, "USER_LOGOUT", "User", actor.getId(), clientIp, null);
        }
    }

    @Transactional(readOnly = true)
    public UserSummaryResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return UserSummaryResponse.from(user);
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(new UserPrincipal(user));
        String rawRefreshToken = TokenHashUtil.generateOpaqueToken();
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(TokenHashUtil.sha256Hex(rawRefreshToken))
                .expiresAt(Instant.now().plusMillis(jwtProperties.getRefreshTokenExpirationMs()))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(
                accessToken,
                rawRefreshToken,
                "Bearer",
                jwtProperties.getAccessTokenExpirationMs() / 1000L,
                UserSummaryResponse.from(user)
        );
    }

    private Company createInitialCompany(String companyName) {
        String baseSlug = SlugUtil.toSlug(companyName);
        String slug = baseSlug;
        while (companyRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + UUID.randomUUID().toString().substring(0, 6);
        }
        Company company = Company.builder()
                .name(companyName)
                .slug(slug)
                .verificationStatus(VerificationStatus.PENDING)
                .build();
        return companyRepository.save(company);
    }
}
