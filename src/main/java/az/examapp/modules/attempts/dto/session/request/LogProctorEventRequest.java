package az.examapp.modules.attempts.dto.session.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogProctorEventRequest {

    @NotBlank
    private String type;

    @NotBlank
    private String severity;

    private String message;

    private Map<String, Object> metadata;
}
