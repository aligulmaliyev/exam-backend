package az.examapp.modules.questions.dto.crud.response;

import az.examapp.common.enums.Difficulty;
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
public class QuestionResponse {
    private UUID id;
    private QuestionType type;
    private Difficulty difficulty;
    private String text;
    private Integer points;
    private List<Map<String, Object>> options;
    private Map<String, Object> correctAnswer;
    private String explanation;
    private List<String> tags;
    private String subject;
    private Boolean active;
}
