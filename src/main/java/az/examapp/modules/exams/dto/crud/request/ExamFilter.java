package az.examapp.modules.exams.dto.crud.request;

import az.examapp.common.enums.ExamStatus;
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
public class ExamFilter {
    private ExamStatus status;
    private String search;
}
