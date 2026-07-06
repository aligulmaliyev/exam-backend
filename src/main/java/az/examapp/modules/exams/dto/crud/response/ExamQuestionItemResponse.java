package az.examapp.modules.exams.dto.crud.response;

import az.examapp.common.enums.QuestionType;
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
public class ExamQuestionItemResponse {
    private UUID examQuestionId;
    private UUID questionId;
    private QuestionType type;
    private String text;
    private Integer points;
    private Integer orderIndex;
}
