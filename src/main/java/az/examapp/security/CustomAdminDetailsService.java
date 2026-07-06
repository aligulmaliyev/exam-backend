package az.examapp.security;

import az.examapp.modules.auth.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomAdminDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;

    @Override
    public CustomAdminDetails loadUserByUsername(String email) {
        return adminRepository.findByEmail(email)
                .map(CustomAdminDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("Admin tapılmadı: " + email));
    }

    public CustomAdminDetails loadById(UUID id) {
        return adminRepository.findById(id)
                .map(CustomAdminDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("Admin tapılmadı: " + id));
    }
}
