package az.examapp.modules.auth.service.impl;

import az.examapp.common.exception.ApiException;
import az.examapp.modules.auth.dto.auth.request.LoginRequest;
import az.examapp.modules.auth.dto.auth.request.RefreshRequest;
import az.examapp.modules.auth.dto.auth.response.LoginResponse;
import az.examapp.modules.auth.entity.Admin;
import az.examapp.modules.auth.entity.AdminRefreshToken;
import az.examapp.modules.auth.repository.AdminRefreshTokenRepository;
import az.examapp.modules.auth.repository.AdminRepository;
import az.examapp.modules.auth.service.AuthService;
import az.examapp.security.CustomAdminDetails;
import az.examapp.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AdminRepository adminRepository;
    private final AdminRefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public LoginResponse login(LoginRequest request) {
        Admin admin = adminRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> ApiException.badRequest("E-poçt və ya şifrə yanlışdır"));
        if (!passwordEncoder.matches(request.getPassword(), admin.getPasswordHash())) {
            throw ApiException.badRequest("E-poçt və ya şifrə yanlışdır");
        }
        if (!Boolean.TRUE.equals(admin.getActive())) {
            throw ApiException.badRequest("Hesab deaktivdir");
        }
        return issueTokens(admin);
    }

    @Override
    public LoginResponse refresh(RefreshRequest request) {
        AdminRefreshToken existing = refreshTokenRepository.findByTokenAndRevokedFalse(request.getRefreshToken())
                .orElseThrow(() -> ApiException.unauthorized("Refresh token etibarsızdır"));
        if (existing.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw ApiException.unauthorized("Refresh token vaxtı bitib");
        }
        existing.setRevoked(true);
        refreshTokenRepository.save(existing);
        return issueTokens(existing.getAdmin());
    }

    @Override
    public void logout(RefreshRequest request, CustomAdminDetails currentAdmin) {
        if (request != null && request.getRefreshToken() != null) {
            refreshTokenRepository.findByTokenAndRevokedFalse(request.getRefreshToken())
                    .ifPresent(t -> {
                        t.setRevoked(true);
                        refreshTokenRepository.save(t);
                    });
        }
        Admin admin = adminRepository.findById(currentAdmin.getId())
                .orElseThrow(() -> ApiException.notFound("Admin", currentAdmin.getId()));
        admin.setTokenVersion(admin.getTokenVersion() + 1);
        adminRepository.save(admin);
    }

    private LoginResponse issueTokens(Admin admin) {
        String accessToken = jwtService.generateToken(
                admin.getId(),
                Map.of("type", "ADMIN", "email", admin.getEmail(), "tokenVersion", admin.getTokenVersion()),
                jwtService.getAccessExpiration()
        );

        AdminRefreshToken refreshToken = new AdminRefreshToken();
        refreshToken.setAdmin(admin);
        refreshToken.setToken(generateOpaqueToken());
        refreshToken.setExpiresAt(OffsetDateTime.now().plusSeconds(jwtService.getRefreshExpiration() / 1000));
        refreshTokenRepository.save(refreshToken);

        return LoginResponse.builder()
                .adminId(admin.getId())
                .email(admin.getEmail())
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .expiresIn(jwtService.getAccessExpiration())
                .build();
    }

    private String generateOpaqueToken() {
        byte[] bytes = new byte[64];
        SECURE_RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
