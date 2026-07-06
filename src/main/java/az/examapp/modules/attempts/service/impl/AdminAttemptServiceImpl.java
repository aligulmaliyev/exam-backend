package az.examapp.modules.attempts.service.impl;

import az.examapp.common.enums.QuestionType;
import az.examapp.common.exception.ApiException;
import az.examapp.modules.attempts.dto.admin.request.GradeAnswerRequest;
import az.examapp.modules.attempts.dto.admin.response.AttemptDetailResponse;
import az.examapp.modules.attempts.dto.admin.response.AttemptQuestionReviewResponse;
import az.examapp.modules.attempts.dto.admin.response.AttemptSummaryResponse;
import az.examapp.modules.attempts.dto.admin.response.ProctorEventResponse;
import az.examapp.modules.attempts.dto.admin.response.ProctorReportResponse;
import az.examapp.modules.attempts.entity.ExamAttempt;
import az.examapp.modules.attempts.entity.ExamAttemptProctorEvent;
import az.examapp.modules.attempts.enums.AttemptStatus;
import az.examapp.modules.attempts.repository.ExamAttemptProctorEventRepository;
import az.examapp.modules.attempts.repository.ExamAttemptRepository;
import az.examapp.modules.attempts.service.AdminAttemptService;
import az.examapp.modules.exams.entity.ExamQuestion;
import az.examapp.modules.exams.repository.ExamQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminAttemptServiceImpl implements AdminAttemptService {

    private static final List<QuestionType> MANUAL_TYPES = List.of(QuestionType.SHORT_ANSWER, QuestionType.ESSAY);

    private final ExamAttemptRepository examAttemptRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final ExamAttemptProctorEventRepository proctorEventRepository;

    @Override
    public List<AttemptSummaryResponse> findByExam(UUID examId) {
        List<ExamQuestion> examQuestions = examQuestionRepository.findByExamIdOrderByOrderIndexAsc(examId);
        return examAttemptRepository.findByExamIdOrderByStartedAtDesc(examId).stream()
                .map(attempt -> toSummary(attempt, examQuestions))
                .toList();
    }

    @Override
    public AttemptDetailResponse findDetail(UUID examId, UUID attemptId) {
        ExamAttempt attempt = getOrThrow(examId, attemptId);
        List<ExamQuestion> examQuestions = examQuestionRepository.findByExamIdOrderByOrderIndexAsc(examId);
        return toDetail(attempt, examQuestions);
    }

    @Override
    @Transactional
    public AttemptDetailResponse gradeAnswer(UUID examId, UUID attemptId, UUID examQuestionId, GradeAnswerRequest request) {
        ExamAttempt attempt = getOrThrow(examId, attemptId);
        if (attempt.getStatus() != AttemptStatus.SUBMITTED && attempt.getStatus() != AttemptStatus.AUTO_SUBMITTED) {
            throw ApiException.badRequest("Yalnız təhvil verilmiş cəhdlər qiymətləndirilə bilər");
        }

        ExamQuestion eq = examQuestionRepository.findById(examQuestionId)
                .orElseThrow(() -> ApiException.notFound("Sual", examQuestionId));
        if (!eq.getExam().getId().equals(examId)) {
            throw ApiException.notFound("Sual", examQuestionId);
        }
        if (!MANUAL_TYPES.contains(eq.getQuestion().getType())) {
            throw ApiException.badRequest("Yalnız qısa cavab və ya esse sualları əl ilə qiymətləndirilə bilər");
        }
        if (request.getEarnedPoints() > eq.getPoints()) {
            throw ApiException.badRequest("Bal sualın maksimum balından çox ola bilməz");
        }

        List<Map<String, Object>> answers = new ArrayList<>(attempt.getAnswers());
        boolean found = false;
        for (Map<String, Object> a : answers) {
            if (examQuestionId.toString().equals(String.valueOf(a.get("examQuestionId")))) {
                a.put("earnedPoints", request.getEarnedPoints());
                a.put("manuallyGraded", true);
                found = true;
                break;
            }
        }
        if (!found) {
            throw ApiException.notFound("Cavab", examQuestionId);
        }
        attempt.setAnswers(answers);

        double total = 0;
        for (Map<String, Object> a : answers) {
            Double earned = toDouble(a.get("earnedPoints"));
            if (earned != null) total += earned;
        }
        attempt.setScore(Math.round(total * 100.0) / 100.0);
        examAttemptRepository.save(attempt);

        List<ExamQuestion> examQuestions = examQuestionRepository.findByExamIdOrderByOrderIndexAsc(examId);
        return toDetail(attempt, examQuestions);
    }

    @Override
    public ProctorReportResponse getProctorReport(UUID examId, UUID attemptId) {
        ExamAttempt attempt = getOrThrow(examId, attemptId);
        List<ExamAttemptProctorEvent> events = proctorEventRepository.findByAttemptIdOrderByOccurredAtAsc(attemptId);

        int flagCount = 0;
        int copyAttemptCount = 0;
        List<String> suspiciousBehaviors = new ArrayList<>();
        boolean sawDevTools = false;
        boolean sawFullscreenExit = false;
        boolean sawRapidAnswers = false;

        for (ExamAttemptProctorEvent event : events) {
            if ("high".equals(event.getSeverity()) || "critical".equals(event.getSeverity())) flagCount++;
            if ("COPY_ATTEMPT".equals(event.getType()) || "CUT_ATTEMPT".equals(event.getType())) copyAttemptCount++;
            if ("DEVTOOLS_OPEN".equals(event.getType())) sawDevTools = true;
            if ("FULLSCREEN_EXIT".equals(event.getType())) sawFullscreenExit = true;
            if ("RAPID_ANSWERS".equals(event.getType())) sawRapidAnswers = true;
        }

        if (attempt.getTabSwitchCount() != null && attempt.getTabSwitchCount() > 0) {
            suspiciousBehaviors.add(attempt.getTabSwitchCount() + " dəfə başqa tab-a keçib");
        }
        if (copyAttemptCount > 0) {
            suspiciousBehaviors.add(copyAttemptCount + " dəfə kopyalama cəhdi edib");
        }
        if (sawDevTools) suspiciousBehaviors.add("Developer Tools açmağa cəhd edib");
        if (sawFullscreenExit) suspiciousBehaviors.add("Tam ekrandan çıxıb");
        if (sawRapidAnswers) suspiciousBehaviors.add("Çox sürətli cavablandırma aşkarlanıb");

        return ProctorReportResponse.builder()
                .integrityScore(attempt.getIntegrityScore())
                .tabSwitchCount(attempt.getTabSwitchCount())
                .copyAttemptCount(copyAttemptCount)
                .flagCount(flagCount)
                .suspiciousBehaviors(suspiciousBehaviors)
                .events(events.stream().map(e -> ProctorEventResponse.builder()
                        .type(e.getType())
                        .severity(e.getSeverity())
                        .message(e.getMessage())
                        .metadata(e.getMetadata())
                        .occurredAt(e.getOccurredAt())
                        .build()).toList())
                .build();
    }

    private AttemptDetailResponse toDetail(ExamAttempt attempt, List<ExamQuestion> examQuestions) {
        Map<String, Map<String, Object>> answersByQuestion = attempt.getAnswers() == null
                ? Map.of()
                : attempt.getAnswers().stream()
                        .collect(Collectors.toMap(a -> String.valueOf(a.get("examQuestionId")), a -> a));

        List<AttemptQuestionReviewResponse> questions = examQuestions.stream().map(eq -> {
            Map<String, Object> saved = answersByQuestion.get(eq.getId().toString());
            return AttemptQuestionReviewResponse.builder()
                    .examQuestionId(eq.getId())
                    .type(eq.getQuestion().getType())
                    .text(eq.getQuestion().getText())
                    .points(eq.getPoints())
                    .earnedPoints(saved == null ? null : toDouble(saved.get("earnedPoints")))
                    .autoGraded(saved != null && Boolean.TRUE.equals(saved.get("autoGraded")))
                    .manuallyGraded(saved != null && Boolean.TRUE.equals(saved.get("manuallyGraded")))
                    .studentAnswer(saved == null ? null : castAnswer(saved.get("answer")))
                    .correctAnswer(eq.getQuestion().getCorrectAnswer())
                    .options(eq.getQuestion().getOptions())
                    .build();
        }).toList();

        return AttemptDetailResponse.builder()
                .id(attempt.getId())
                .participantFirstName(attempt.getParticipantFirstName())
                .participantLastName(attempt.getParticipantLastName())
                .participantPhone(attempt.getParticipantPhone())
                .participantGrade(attempt.getParticipantGrade())
                .status(attempt.getStatus().name())
                .score(attempt.getScore())
                .maxScore(attempt.getMaxScore())
                .percentage(percentage(attempt))
                .passed(passed(attempt))
                .startedAt(attempt.getStartedAt())
                .submittedAt(attempt.getSubmittedAt())
                .integrityScore(attempt.getIntegrityScore())
                .tabSwitchCount(attempt.getTabSwitchCount())
                .pendingManualGrading(countPendingManualGrading(attempt, examQuestions))
                .questions(questions)
                .build();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> castAnswer(Object value) {
        return value instanceof Map ? (Map<String, Object>) value : null;
    }

    private Double toDouble(Object value) {
        return value instanceof Number number ? number.doubleValue() : null;
    }

    private AttemptSummaryResponse toSummary(ExamAttempt attempt, List<ExamQuestion> examQuestions) {
        return AttemptSummaryResponse.builder()
                .id(attempt.getId())
                .participantFirstName(attempt.getParticipantFirstName())
                .participantLastName(attempt.getParticipantLastName())
                .participantPhone(attempt.getParticipantPhone())
                .participantGrade(attempt.getParticipantGrade())
                .status(attempt.getStatus().name())
                .score(attempt.getScore())
                .maxScore(attempt.getMaxScore())
                .percentage(percentage(attempt))
                .passed(passed(attempt))
                .startedAt(attempt.getStartedAt())
                .submittedAt(attempt.getSubmittedAt())
                .integrityScore(attempt.getIntegrityScore())
                .tabSwitchCount(attempt.getTabSwitchCount())
                .pendingManualGrading(countPendingManualGrading(attempt, examQuestions))
                .build();
    }

    private Integer countPendingManualGrading(ExamAttempt attempt, List<ExamQuestion> examQuestions) {
        if (attempt.getStatus() != AttemptStatus.SUBMITTED && attempt.getStatus() != AttemptStatus.AUTO_SUBMITTED) {
            return null;
        }
        Set<String> manualQuestionIds = examQuestions.stream()
                .filter(eq -> MANUAL_TYPES.contains(eq.getQuestion().getType()))
                .map(eq -> eq.getId().toString())
                .collect(Collectors.toSet());
        if (manualQuestionIds.isEmpty()) return 0;

        Map<String, Map<String, Object>> answersByQuestion = attempt.getAnswers() == null
                ? Map.of()
                : attempt.getAnswers().stream()
                        .collect(Collectors.toMap(a -> String.valueOf(a.get("examQuestionId")), a -> a));

        int pending = 0;
        for (String qid : manualQuestionIds) {
            Map<String, Object> saved = answersByQuestion.get(qid);
            if (saved == null || !Boolean.TRUE.equals(saved.get("manuallyGraded"))) {
                pending++;
            }
        }
        return pending;
    }

    private Double percentage(ExamAttempt attempt) {
        if (attempt.getScore() == null || attempt.getMaxScore() == null || attempt.getMaxScore() == 0) return null;
        return Math.round((attempt.getScore() / attempt.getMaxScore()) * 10000) / 100.0;
    }

    private Boolean passed(ExamAttempt attempt) {
        Double pct = percentage(attempt);
        if (pct == null) return null;
        return pct >= attempt.getExam().getPassMark();
    }

    private ExamAttempt getOrThrow(UUID examId, UUID attemptId) {
        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> ApiException.notFound("Cəhd", attemptId));
        if (!attempt.getExam().getId().equals(examId)) {
            throw ApiException.notFound("Cəhd", attemptId);
        }
        return attempt;
    }
}
