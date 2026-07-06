package az.examapp.modules.questions.service;

import az.examapp.common.response.PageResponse;
import az.examapp.modules.questions.dto.crud.request.CreateQuestionRequest;
import az.examapp.modules.questions.dto.crud.request.QuestionFilter;
import az.examapp.modules.questions.dto.crud.request.UpdateQuestionRequest;
import az.examapp.modules.questions.dto.crud.response.QuestionResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface QuestionService {
    QuestionResponse create(CreateQuestionRequest request);
    QuestionResponse update(UUID id, UpdateQuestionRequest request);
    QuestionResponse findById(UUID id);
    PageResponse<QuestionResponse> findAll(QuestionFilter filter, Pageable pageable);
    void delete(UUID id);
}
