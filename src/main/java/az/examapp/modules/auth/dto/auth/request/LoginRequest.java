package az.examapp.modules.auth.dto.auth.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequest {

    @NotBlank(message = "E-poçt boş ola bilməz")
    @Email(message = "E-poçt düzgün formatda deyil")
    private String email;

    @NotBlank(message = "Şifrə boş ola bilməz")
    private String password;
}
