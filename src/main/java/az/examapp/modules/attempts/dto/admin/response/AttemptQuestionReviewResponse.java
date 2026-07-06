package az.examapp.modules.attempts.dto.admin.response;

import az.examapp.common.enums.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttemptQuestionReviewResponse {
    private UUID examQuestionId;
    private QuestionType type;
    private String text;
    private Integer points;
    private Double earnedPoints;
    private Boolean autoGraded;
    private Boolean manuallyGraded;
    private Map<String, Object> studentAnswer;
    private Map<String, Object> correctAnswer;
    private List<Map<String, Object>> options;
}
