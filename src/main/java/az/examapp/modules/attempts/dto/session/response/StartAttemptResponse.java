package az.examapp.modules.attempts.dto.session.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StartAttemptResponse {
    private UUID attemptId;
    private String attemptToken;
    private OffsetDateTime expiresAt;
    private String examTitle;
    private Integer durationMinutes;
    private List<AttemptQuestionResponse> questions;
    private Map<String, Object> proctorConfig;
}
