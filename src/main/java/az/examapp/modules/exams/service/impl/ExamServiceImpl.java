package az.examapp.modules.exams.service.impl;

import az.examapp.common.enums.ExamStatus;
import az.examapp.common.exception.ApiException;
import az.examapp.common.response.PageResponse;
import az.examapp.modules.exams.dto.crud.request.CreateExamRequest;
import az.examapp.modules.exams.dto.crud.request.ExamFilter;
import az.examapp.modules.exams.dto.crud.request.UpdateExamRequest;
import az.examapp.modules.exams.dto.crud.response.ExamDetailResponse;
import az.examapp.modules.exams.dto.crud.response.ExamQuestionItemResponse;
import az.examapp.modules.exams.dto.crud.response.ExamResponse;
import az.examapp.modules.exams.entity.Exam;
import az.examapp.modules.exams.entity.ExamQuestion;
import az.examapp.modules.exams.helper.ExamSpecifications;
import az.examapp.modules.exams.mapper.ExamMapper;
import az.examapp.modules.attempts.repository.ExamAttemptRepository;
import az.examapp.modules.exams.repository.ExamQuestionRepository;
import az.examapp.modules.exams.repository.ExamRepository;
import az.examapp.modules.exams.service.ExamService;
import az.examapp.modules.questions.entity.Question;
import az.examapp.modules.questions.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final QuestionRepository questionRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final ExamMapper examMapper;

    @Override
    public ExamDetailResponse create(CreateExamRequest request) {
        Exam exam = new Exam();
        exam.setTitle(request.getTitle());
        exam.setDescription(request.getDescription());
        exam.setDurationMinutes(request.getDurationMinutes());
        exam.setPassMark(request.getPassMark());
        if (request.getShuffleQuestions() != null) exam.setShuffleQuestions(request.getShuffleQuestions());
        if (request.getShuffleOptions() != null) exam.setShuffleOptions(request.getShuffleOptions());
        if (request.getShowResultToParticipant() != null) exam.setShowResultToParticipant(request.getShowResultToParticipant());
        if (request.getProctorConfig() != null) exam.setProctorConfig(request.getProctorConfig());
        exam = examRepository.save(exam);

        attachQuestions(exam, request.getQuestionIds());
        return toDetail(exam);
    }

    @Override
    public ExamDetailResponse update(UUID id, UpdateExamRequest request) {
        Exam exam = getOrThrow(id);
        exam.setTitle(request.getTitle());
        exam.setDescription(request.getDescription());
        exam.setDurationMinutes(request.getDurationMinutes());
        exam.setPassMark(request.getPassMark());
        if (request.getShuffleQuestions() != null) exam.setShuffleQuestions(request.getShuffleQuestions());
        if (request.getShuffleOptions() != null) exam.setShuffleOptions(request.getShuffleOptions());
        if (request.getShowResultToParticipant() != null) exam.setShowResultToParticipant(request.getShowResultToParticipant());
        if (request.getProctorConfig() != null) exam.setProctorConfig(request.getProctorConfig());
        exam = examRepository.save(exam);

        if (request.getQuestionIds() != null) {
            examQuestionRepository.deleteByExamId(exam.getId());
            attachQuestions(exam, request.getQuestionIds());
        }
        return toDetail(exam);
    }

    @Override
    @Transactional(readOnly = true)
    public ExamDetailResponse findById(UUID id) {
        return toDetail(getOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ExamResponse> findAll(ExamFilter filter, Pageable pageable) {
        Page<Exam> page = examRepository.findAll(ExamSpecifications.fromFilter(filter), pageable);
        return new PageResponse<>(
                page.getContent().stream().map(exam -> {
                    ExamResponse response = examMapper.toResponse(exam);
                    response.setAttemptCount(examAttemptRepository.countByExamId(exam.getId()));
                    return response;
                }).toList(),
                page.getTotalElements(),
                pageable.getPageNumber() + 1,
                pageable.getPageSize()
        );
    }

    @Override
    public void delete(UUID id) {
        Exam exam = getOrThrow(id);
        exam.setDeletedAt(OffsetDateTime.now());
        examRepository.save(exam);
    }

    @Override
    public ExamDetailResponse publish(UUID id) {
        Exam exam = getOrThrow(id);
        if (exam.getQuestionCount() == null || exam.getQuestionCount() == 0) {
            throw ApiException.badRequest("İmtahanda ən azı bir sual olmalıdır");
        }
        if (exam.getPublicToken() == null) {
            exam.setPublicToken(UUID.randomUUID());
        }
        exam.setStatus(ExamStatus.PUBLISHED);
        examRepository.save(exam);
        return toDetail(exam);
    }

    @Override
    public ExamDetailResponse close(UUID id) {
        Exam exam = getOrThrow(id);
        exam.setStatus(ExamStatus.CLOSED);
        examRepository.save(exam);
        return toDetail(exam);
    }

    @Override
    public ExamDetailResponse reopen(UUID id) {
        Exam exam = getOrThrow(id);
        if (exam.getStatus() != ExamStatus.CLOSED) {
            throw ApiException.badRequest("Yalnız bağlanmış imtahanlar yenidən aktiv edilə bilər");
        }
        exam.setStatus(ExamStatus.PUBLISHED);
        examRepository.save(exam);
        return toDetail(exam);
    }

    @Override
    public ExamDetailResponse duplicate(UUID id) {
        Exam source = getOrThrow(id);

        Exam copy = new Exam();
        copy.setTitle(source.getTitle() + " (Kopya)");
        copy.setDescription(source.getDescription());
        copy.setDurationMinutes(source.getDurationMinutes());
        copy.setPassMark(source.getPassMark());
        copy.setShuffleQuestions(source.getShuffleQuestions());
        copy.setShuffleOptions(source.getShuffleOptions());
        copy.setShowResultToParticipant(source.getShowResultToParticipant());
        copy.setProctorConfig(source.getProctorConfig());
        copy.setStatus(ExamStatus.DRAFT);
        copy = examRepository.save(copy);

        List<ExamQuestion> sourceQuestions = examQuestionRepository.findByExamIdOrderByOrderIndexAsc(source.getId());
        int totalPoints = 0;
        for (ExamQuestion sq : sourceQuestions) {
            ExamQuestion eq = new ExamQuestion();
            eq.setExam(copy);
            eq.setQuestion(sq.getQuestion());
            eq.setOrderIndex(sq.getOrderIndex());
            eq.setPoints(sq.getPoints());
            examQuestionRepository.save(eq);
            totalPoints += sq.getPoints();
        }
        copy.setQuestionCount(sourceQuestions.size());
        copy.setTotalPoints(totalPoints);
        copy = examRepository.save(copy);

        return toDetail(copy);
    }

    private void attachQuestions(Exam exam, List<UUID> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            exam.setQuestionCount(0);
            exam.setTotalPoints(0);
            examRepository.save(exam);
            return;
        }
        int order = 0;
        int totalPoints = 0;
        for (UUID questionId : questionIds) {
            Question question = questionRepository.findById(questionId)
                    .orElseThrow(() -> ApiException.notFound("Sual", questionId));
            ExamQuestion examQuestion = new ExamQuestion();
            examQuestion.setExam(exam);
            examQuestion.setQuestion(question);
            examQuestion.setOrderIndex(order++);
            examQuestion.setPoints(question.getPoints());
            examQuestionRepository.save(examQuestion);
            totalPoints += question.getPoints();
        }
        exam.setQuestionCount(questionIds.size());
        exam.setTotalPoints(totalPoints);
        examRepository.save(exam);
    }

    private ExamDetailResponse toDetail(Exam exam) {
        List<ExamQuestionItemResponse> questions = examQuestionRepository.findByExamIdOrderByOrderIndexAsc(exam.getId())
                .stream()
                .map(eq -> ExamQuestionItemResponse.builder()
                        .examQuestionId(eq.getId())
                        .questionId(eq.getQuestion().getId())
                        .type(eq.getQuestion().getType())
                        .text(eq.getQuestion().getText())
                        .points(eq.getPoints())
                        .orderIndex(eq.getOrderIndex())
                        .build())
                .toList();

        return ExamDetailResponse.builder()
                .id(exam.getId())
                .title(exam.getTitle())
                .description(exam.getDescription())
                .durationMinutes(exam.getDurationMinutes())
                .passMark(exam.getPassMark())
                .status(exam.getStatus())
                .publicToken(exam.getPublicToken())
                .shuffleQuestions(exam.getShuffleQuestions())
                .shuffleOptions(exam.getShuffleOptions())
                .showResultToParticipant(exam.getShowResultToParticipant())
                .proctorConfig(exam.getProctorConfig() == null ? Map.of() : exam.getProctorConfig())
                .questionCount(exam.getQuestionCount())
                .totalPoints(exam.getTotalPoints())
                .questions(questions)
                .createdAt(exam.getCreatedAt())
                .build();
    }

    private Exam getOrThrow(UUID id) {
        return examRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("İmtahan", id));
    }
}
