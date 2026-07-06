package az.examapp.modules.exams.dto.crud.response;

import az.examapp.common.enums.ExamStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamResponse {
    private UUID id;
    private String title;
    private String description;
    private Integer durationMinutes;
    private Integer passMark;
    private ExamStatus status;
    private UUID publicToken;
    private Boolean shuffleQuestions;
    private Boolean shuffleOptions;
    private Boolean showResultToParticipant;
    private Integer questionCount;
    private Integer totalPoints;
    private OffsetDateTime createdAt;
    private Long attemptCount;
}
