package az.examapp.modules.questions.dto.crud.request;

import az.examapp.common.enums.Difficulty;
import az.examapp.common.enums.QuestionType;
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
public class QuestionFilter {
    private QuestionType type;
    private Difficulty difficulty;
    private String subject;
    private String search;
}
