package az.examapp.modules.auth;

import az.examapp.modules.auth.entity.Admin;
import az.examapp.modules.auth.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Seeds the single fixed admin account from env-provided credentials on first boot. */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeeder implements ApplicationRunner {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.seed-email}")
    private String seedEmail;

    @Value("${app.admin.seed-password}")
    private String seedPassword;

    @Override
    public void run(ApplicationArguments args) {
        if (adminRepository.existsByEmail(seedEmail)) {
            return;
        }
        Admin admin = new Admin();
        admin.setEmail(seedEmail);
        admin.setPasswordHash(passwordEncoder.encode(seedPassword));
        admin.setActive(true);
        adminRepository.save(admin);
        log.info("Seeded initial admin account: {}", seedEmail);
    }
}
