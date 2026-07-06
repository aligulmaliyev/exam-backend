package az.examapp.modules.questions.service.impl;

import az.examapp.common.exception.ApiException;
import az.examapp.common.response.PageResponse;
import az.examapp.modules.questions.dto.crud.request.CreateQuestionRequest;
import az.examapp.modules.questions.dto.crud.request.QuestionFilter;
import az.examapp.modules.questions.dto.crud.request.UpdateQuestionRequest;
import az.examapp.modules.questions.dto.crud.response.QuestionResponse;
import az.examapp.modules.questions.entity.Question;
import az.examapp.modules.questions.helper.QuestionSpecifications;
import az.examapp.modules.questions.mapper.QuestionMapper;
import az.examapp.modules.questions.repository.QuestionRepository;
import az.examapp.modules.questions.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionMapper questionMapper;

    @Override
    public QuestionResponse create(CreateQuestionRequest request) {
        Question question = questionMapper.toEntity(request);
        return questionMapper.toResponse(questionRepository.save(question));
    }

    @Override
    public QuestionResponse update(UUID id, UpdateQuestionRequest request) {
        Question question = getOrThrow(id);
        questionMapper.updateEntity(request, question);
        return questionMapper.toResponse(questionRepository.save(question));
    }

    @Override
    @Transactional(readOnly = true)
    public QuestionResponse findById(UUID id) {
        return questionMapper.toResponse(getOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<QuestionResponse> findAll(QuestionFilter filter, Pageable pageable) {
        Page<Question> page = questionRepository.findAll(QuestionSpecifications.fromFilter(filter), pageable);
        return new PageResponse<>(
                page.getContent().stream().map(questionMapper::toResponse).toList(),
                page.getTotalElements(),
                pageable.getPageNumber() + 1,
                pageable.getPageSize()
        );
    }

    @Override
    public void delete(UUID id) {
        Question question = getOrThrow(id);
        question.setDeletedAt(OffsetDateTime.now());
        questionRepository.save(question);
    }

    private Question getOrThrow(UUID id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Sual", id));
    }
}
