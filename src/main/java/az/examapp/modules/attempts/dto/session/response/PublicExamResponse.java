package az.examapp.modules.attempts.dto.session.response;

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
public class PublicExamResponse {
    private UUID id;
    private String title;
    private String description;
    private Integer durationMinutes;
    private Integer questionCount;
    private Integer totalPoints;
}
