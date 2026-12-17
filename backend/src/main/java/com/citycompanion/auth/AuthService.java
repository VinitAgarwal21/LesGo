package com.citycompanion.auth;

import com.citycompanion.auth.dto.AuthResponse;
import com.citycompanion.auth.dto.LoginRequest;
import com.citycompanion.auth.dto.RefreshTokenRequest;
import com.citycompanion.auth.dto.RegisterRequest;
import com.citycompanion.common.exception.BadRequestException;
import com.citycompanion.common.exception.ConflictException;
import com.citycompanion.common.exception.UnauthorizedException;
import com.citycompanion.user.User;
import com.citycompanion.user.UserRepository;
import com.citycompanion.user.dto.UserMeDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final long refreshExpirationMs;

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.jwt.refresh-expiration-ms:604800000}") long refreshExpirationMs
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists");
        }
        if ((request.latitude() == null) != (request.longitude() == null)) {
            throw new BadRequestException("Both latitude and longitude must be provided together");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole("USER");
        user.setCity(request.city() != null ? request.city().trim() : null);
        user.setLatitude(request.latitude());
        user.setLongitude(request.longitude());
        if (request.interests() != null) {
            user.setInterests(normalizeInterests(request.interests()));
        }

        User saved = userRepository.save(user);
        return issueTokenPair(saved, UUID.randomUUID());
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        return issueTokenPair(user, UUID.randomUUID());
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String tokenHash = sha256Hex(request.refreshToken());
        RefreshToken existing = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (existing.isRevoked()) {
            // Token reuse detected: revoke the entire family to prevent replay
            refreshTokenRepository.revokeFamily(existing.getFamilyId());
            throw new UnauthorizedException("Refresh token was already used or revoked");
        }

        if (existing.getExpiresAt().isBefore(Instant.now())) {
            existing.setRevoked(true);
            refreshTokenRepository.save(existing);
            throw new UnauthorizedException("Refresh token has expired");
        }

        User user = userRepository.findById(existing.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User account no longer exists"));

        String rawNewRefresh = generateOpaqueToken();
        String newHash = sha256Hex(rawNewRefresh);

        existing.setRevoked(true);
        existing.setReplacedByTokenHash(newHash);
        refreshTokenRepository.save(existing);

        RefreshToken rotated = new RefreshToken();
        rotated.setUserId(user.getId());
        rotated.setTokenHash(newHash);
        rotated.setFamilyId(existing.getFamilyId());
        rotated.setExpiresAt(Instant.now().plusMillis(refreshExpirationMs));
        refreshTokenRepository.save(rotated);

        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        return new AuthResponse(
                accessToken,
                rawNewRefresh,
                "Bearer",
                jwtService.getAccessExpirationSeconds(),
                UserMeDto.from(user)
        );
    }

    @Transactional
    public void logout(UUID userId, String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            String tokenHash = sha256Hex(refreshToken);
            refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(rt -> {
                if (userId == null || rt.getUserId().equals(userId)) {
                    refreshTokenRepository.revokeFamily(rt.getFamilyId());
                }
            });
        } else if (userId != null) {
            refreshTokenRepository.revokeAllForUser(userId);
        }
    }

    private AuthResponse issueTokenPair(User user, UUID familyId) {
        String rawRefresh = generateOpaqueToken();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(user.getId());
        refreshToken.setTokenHash(sha256Hex(rawRefresh));
        refreshToken.setFamilyId(familyId);
        refreshToken.setExpiresAt(Instant.now().plusMillis(refreshExpirationMs));
        refreshTokenRepository.save(refreshToken);

        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        return new AuthResponse(
                accessToken,
                rawRefresh,
                "Bearer",
                jwtService.getAccessExpirationSeconds(),
                UserMeDto.from(user)
        );
    }

    private static Set<String> normalizeInterests(Set<String> raw) {
        return raw.stream()
                .filter(s -> s != null && !s.isBlank())
                .map(s -> s.trim().toUpperCase())
                .collect(Collectors.toSet());
    }

    private static String generateOpaqueToken() {
        byte[] bytes = new byte[48];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }
}
