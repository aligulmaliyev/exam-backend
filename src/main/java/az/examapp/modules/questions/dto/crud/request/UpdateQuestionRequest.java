package az.examapp.modules.questions.dto.crud.request;

import az.examapp.common.enums.Difficulty;
import az.examapp.common.enums.QuestionType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateQuestionRequest {

    @NotNull(message = "Sual tipi tələb olunur")
    private QuestionType type;

    private Difficulty difficulty;

    @NotBlank(message = "Sual mətni boş ola bilməz")
    private String text;

    @NotNull(message = "Bal tələb olunur")
    @Min(value = 1, message = "Bal 1-dən az ola bilməz")
    private Integer points;

    private List<Map<String, Object>> options;

    private Map<String, Object> correctAnswer;

    private String explanation;

    private List<String> tags;

    private String subject;

    private Boolean active;
}
