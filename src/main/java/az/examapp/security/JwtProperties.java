package az.examapp.security;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    @NotBlank
    @Size(min = 32, message = "JWT_SECRET ən azı 32 simvol olmalıdır")
    private String secret;

    @Min(1000)
    private long expiration = 900_000L;

    @Min(1000)
    private long refreshExpiration = 2_592_000_000L;
}
