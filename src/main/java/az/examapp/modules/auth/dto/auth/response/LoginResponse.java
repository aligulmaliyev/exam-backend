package az.examapp.modules.auth.dto.auth.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {

    private UUID adminId;
    private String email;
    private String accessToken;
    private String refreshToken;
    private long expiresIn;
}
