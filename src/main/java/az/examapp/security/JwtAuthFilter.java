package az.examapp.security;

import az.examapp.config.SecurityConfig;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/** Validates the ADMIN bearer JWT (issued at /admin/auth/login) and populates the SecurityContext. */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomAdminDetailsService adminDetailsService;

    private static final List<RequestMatcher> PUBLIC_MATCHERS = Arrays.stream(SecurityConfig.PUBLIC_PATHS)
            .map(AntPathRequestMatcher::new)
            .map(RequestMatcher.class::cast)
            .toList();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return PUBLIC_MATCHERS.stream().anyMatch(m -> m.matches(request));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        String token = header.substring(7);
        try {
            if (jwtService.isTokenValid(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
                Claims claims = jwtService.extractAllClaims(token);
                if (!"ADMIN".equals(claims.get("type", String.class))) {
                    filterChain.doFilter(request, response);
                    return;
                }
                UUID adminId = jwtService.extractSubject(token);
                CustomAdminDetails adminDetails = adminDetailsService.loadById(adminId);
                Integer tokenVersion = claims.get("tokenVersion", Integer.class);
                if (adminDetails.isEnabled() && tokenVersion != null && tokenVersion.equals(adminDetails.getTokenVersion())) {
                    var authToken = new UsernamePasswordAuthenticationToken(adminDetails, null, adminDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception ex) {
            log.warn("JWT validation failed: {}", ex.getMessage());
        }
        filterChain.doFilter(request, response);
    }
}
