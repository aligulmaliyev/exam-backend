package az.examapp.modules.exams.mapper;

import az.examapp.modules.exams.dto.crud.response.ExamResponse;
import az.examapp.modules.exams.entity.Exam;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ExamMapper {
    @Mapping(target = "attemptCount", ignore = true)
    ExamResponse toResponse(Exam exam);
}
