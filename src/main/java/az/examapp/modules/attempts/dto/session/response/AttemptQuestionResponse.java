package az.examapp.modules.attempts.dto.session.response;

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
public class AttemptQuestionResponse {
    private UUID examQuestionId;
    private QuestionType type;
    private String text;
    private Integer points;
    private List<Map<String, Object>> options;

    /** MATCHING only — left/right columns derived from correctAnswer.pairs, pairing hidden. */
    private List<String> matchingLeftItems;
    private List<String> matchingRightItems;
}
