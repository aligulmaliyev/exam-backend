package az.examapp.modules.questions.mapper;

import az.examapp.modules.questions.dto.crud.request.CreateQuestionRequest;
import az.examapp.modules.questions.dto.crud.request.UpdateQuestionRequest;
import az.examapp.modules.questions.dto.crud.response.QuestionResponse;
import az.examapp.modules.questions.entity.Question;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface QuestionMapper {

    Question toEntity(CreateQuestionRequest request);

    QuestionResponse toResponse(Question question);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(UpdateQuestionRequest request, @MappingTarget Question question);
}
