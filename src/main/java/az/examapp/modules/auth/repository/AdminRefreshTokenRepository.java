package az.examapp.modules.auth.repository;

import az.examapp.modules.auth.entity.AdminRefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AdminRefreshTokenRepository extends JpaRepository<AdminRefreshToken, UUID> {
    Optional<AdminRefreshToken> findByTokenAndRevokedFalse(String token);
    void deleteByAdminId(UUID adminId);
}
