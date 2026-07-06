package az.examapp.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Guards /public/attempts/** — there is no logged-in identity here, only a
 * short-lived, single-purpose JWT minted at start-attempt time (claims: type=ATTEMPT,
 * examId; subject=attemptId). This filter validates the token AND cross-checks its
 * attemptId claim against the {attemptId} path variable, then rejects with 401 itself
 * since the Spring Security authorization layer treats this whole path as permitAll.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AttemptAuthFilter extends OncePerRequestFilter {

    private static final Pattern ATTEMPT_PATH = Pattern.compile("/public/attempts/([0-9a-fA-F-]{36})(/.*)?");

    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !ATTEMPT_PATH.matcher(request.getServletPath()).matches();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        Matcher matcher = ATTEMPT_PATH.matcher(request.getServletPath());
        String pathAttemptId = matcher.matches() ? matcher.group(1) : null;

        String header = request.getHeader("Authorization");
        String token = header != null && header.startsWith("Bearer ") ? header.substring(7) : null;

        if (token == null || !jwtService.isTokenValid(token)) {
            reject(response, "Cəhd tokeni etibarsızdır");
            return;
        }

        Claims claims = jwtService.extractAllClaims(token);
        boolean isAttemptToken = "ATTEMPT".equals(claims.get("type", String.class));
        boolean matchesPath = claims.getSubject() != null && claims.getSubject().equalsIgnoreCase(pathAttemptId);

        if (!isAttemptToken || !matchesPath) {
            reject(response, "Cəhd tokeni bu imtahana aid deyil");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void reject(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        Map<String, Object> body = Map.of(
                "success", false,
                "error", Map.of("code", "UNAUTHORIZED", "message", message)
        );
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
