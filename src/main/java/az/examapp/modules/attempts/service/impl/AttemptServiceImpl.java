package az.examapp.modules.attempts.service.impl;

import az.examapp.common.enums.ExamStatus;
import az.examapp.common.exception.ApiException;
import az.examapp.modules.attempts.dto.session.request.LogProctorEventRequest;
import az.examapp.modules.attempts.dto.session.request.SaveAnswerRequest;
import az.examapp.modules.attempts.dto.session.request.StartAttemptRequest;
import az.examapp.modules.attempts.dto.session.response.AttemptStatusResponse;
import az.examapp.modules.attempts.dto.session.response.PublicExamResponse;
import az.examapp.modules.attempts.dto.session.response.StartAttemptResponse;
import az.examapp.modules.attempts.dto.session.response.SubmitAttemptResponse;
import az.examapp.modules.attempts.entity.ExamAttempt;
import az.examapp.modules.attempts.entity.ExamAttemptProctorEvent;
import az.examapp.modules.attempts.enums.AttemptStatus;
import az.examapp.modules.attempts.helper.AttemptSessionHelper;
import az.examapp.modules.attempts.helper.AutoGradeHelper;
import az.examapp.modules.attempts.helper.IntegrityScoreHelper;
import az.examapp.modules.attempts.repository.ExamAttemptProctorEventRepository;
import az.examapp.modules.attempts.repository.ExamAttemptRepository;
import az.examapp.modules.attempts.service.AttemptService;
import az.examapp.modules.exams.entity.Exam;
import az.examapp.modules.exams.entity.ExamQuestion;
import az.examapp.modules.exams.repository.ExamQuestionRepository;
import az.examapp.modules.exams.repository.ExamRepository;
import az.examapp.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AttemptServiceImpl implements AttemptService {

    private static final long EXPIRY_BUFFER_MS = 5 * 60 * 1000L;

    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final ExamAttemptProctorEventRepository proctorEventRepository;
    private final AttemptSessionHelper attemptSessionHelper;
    private final AutoGradeHelper autoGradeHelper;
    private final IntegrityScoreHelper integrityScoreHelper;
    private final JwtService jwtService;

    @Override
    @Transactional(readOnly = true)
    public PublicExamResponse getPublicExam(UUID publicToken) {
        Exam exam = findPublishedExam(publicToken);
        return PublicExamResponse.builder()
                .id(exam.getId())
                .title(exam.getTitle())
                .description(exam.getDescription())
                .durationMinutes(exam.getDurationMinutes())
                .questionCount(exam.getQuestionCount())
                .totalPoints(exam.getTotalPoints())
                .build();
    }

    @Override
    public StartAttemptResponse startAttempt(UUID publicToken, StartAttemptRequest request) {
        Exam exam = findPublishedExam(publicToken);

        ExamAttempt attempt = new ExamAttempt();
        attempt.setExam(exam);
        attempt.setParticipantFirstName(request.getFirstName());
        attempt.setParticipantLastName(request.getLastName());
        attempt.setParticipantPhone(request.getPhone());
        attempt.setParticipantGrade(request.getGrade());
        attempt.setStatus(AttemptStatus.IN_PROGRESS);
        OffsetDateTime now = OffsetDateTime.now();
        attempt.setStartedAt(now);
        attempt.setExpiresAt(now.plusMinutes(exam.getDurationMinutes()).plusSeconds(EXPIRY_BUFFER_MS / 1000));
        attempt.setAnswers(new ArrayList<>());
        attempt = examAttemptRepository.save(attempt);

        List<ExamQuestion> examQuestions = examQuestionRepository.findByExamIdOrderByOrderIndexAsc(exam.getId());
        long expirationMs = (exam.getDurationMinutes() * 60_000L) + EXPIRY_BUFFER_MS;
        String attemptToken = jwtService.generateToken(
                attempt.getId(),
                Map.of("type", "ATTEMPT", "examId", exam.getId().toString()),
                expirationMs
        );

        return StartAttemptResponse.builder()
                .attemptId(attempt.getId())
                .attemptToken(attemptToken)
                .expiresAt(attempt.getExpiresAt())
                .examTitle(exam.getTitle())
                .durationMinutes(exam.getDurationMinutes())
                .questions(attemptSessionHelper.buildQuestions(exam, examQuestions, attempt.getId()))
                .proctorConfig(exam.getProctorConfig() == null ? Map.of() : exam.getProctorConfig())
                .build();
    }

    @Override
    public void saveAnswer(UUID attemptId, SaveAnswerRequest request) {
        ExamAttempt attempt = getOrThrow(attemptId);
        if (autoSubmitIfExpired(attempt)) {
            throw ApiException.conflict("Vaxt bitib, imtahan avtomatik təhvil verildi");
        }
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw ApiException.conflict("Bu imtahan artıq tamamlanıb");
        }

        List<Map<String, Object>> answers = new ArrayList<>(attempt.getAnswers());
        answers.removeIf(a -> request.getExamQuestionId().toString().equals(String.valueOf(a.get("examQuestionId"))));
        Map<String, Object> entry = new HashMap<>();
        entry.put("examQuestionId", request.getExamQuestionId().toString());
        entry.put("answer", request.getAnswer());
        entry.put("flagged", Boolean.TRUE.equals(request.getFlagged()));
        answers.add(entry);
        attempt.setAnswers(answers);
        examAttemptRepository.save(attempt);
    }

    @Override
    public SubmitAttemptResponse submitAttempt(UUID attemptId) {
        ExamAttempt attempt = examAttemptRepository.findByIdWithLock(attemptId)
                .orElseThrow(() -> ApiException.notFound("Cəhd", attemptId));

        if (attempt.getStatus() == AttemptStatus.SUBMITTED || attempt.getStatus() == AttemptStatus.AUTO_SUBMITTED) {
            return buildSubmitResponse(attempt);
        }

        gradeAndFinalize(attempt, AttemptStatus.SUBMITTED);
        return buildSubmitResponse(attempt);
    }

    @Override
    @Transactional(readOnly = true)
    public AttemptStatusResponse getStatus(UUID attemptId) {
        ExamAttempt attempt = getOrThrow(attemptId);
        long remaining = Math.max(0, java.time.Duration.between(OffsetDateTime.now(), attempt.getExpiresAt()).getSeconds());
        return AttemptStatusResponse.builder()
                .status(attempt.getStatus().name())
                .remainingSeconds(remaining)
                .build();
    }

    @Override
    public void logProctorEvent(UUID attemptId, LogProctorEventRequest request) {
        ExamAttempt attempt = getOrThrow(attemptId);
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            return;
        }

        ExamAttemptProctorEvent event = new ExamAttemptProctorEvent();
        event.setAttempt(attempt);
        event.setType(request.getType());
        event.setSeverity(request.getSeverity());
        event.setMessage(request.getMessage());
        event.setMetadata(request.getMetadata());
        event.setOccurredAt(OffsetDateTime.now());
        proctorEventRepository.save(event);

        if ("TAB_SWITCH".equals(request.getType())) {
            attempt.setTabSwitchCount(attempt.getTabSwitchCount() + 1);
            examAttemptRepository.save(attempt);
        }

        enforceTabSwitchSafetyNet(attempt);
    }

    /**
     * Server-side safety net mirroring the client's 3-strike auto-submit: a modified
     * client shouldn't be able to bypass the strike limit by simply not calling submit.
     */
    private void enforceTabSwitchSafetyNet(ExamAttempt attempt) {
        Map<String, Object> config = attempt.getExam().getProctorConfig();
        if (config == null) return;
        boolean detectTabSwitch = Boolean.TRUE.equals(config.get("detectTabSwitch"));
        boolean autoSubmitAction = "auto_submit".equals(config.get("tabSwitchAction"));
        if (!detectTabSwitch || !autoSubmitAction) return;

        Object maxWarningsRaw = config.get("maxTabSwitchWarnings");
        int maxWarnings = maxWarningsRaw instanceof Number number ? number.intValue() : 3;
        if (attempt.getTabSwitchCount() >= maxWarnings) {
            gradeAndFinalize(attempt, AttemptStatus.AUTO_SUBMITTED);
        }
    }

    private Exam findPublishedExam(UUID publicToken) {
        Exam exam = examRepository.findByPublicToken(publicToken)
                .orElseThrow(() -> ApiException.notFound("İmtahan", publicToken));
        if (exam.getStatus() != ExamStatus.PUBLISHED) {
            throw ApiException.conflict("İmtahan hazırda əlçatan deyil");
        }
        return exam;
    }

    private ExamAttempt getOrThrow(UUID attemptId) {
        return examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> ApiException.notFound("Cəhd", attemptId));
    }

    /** Returns true if the attempt was just auto-submitted due to time expiry. */
    private boolean autoSubmitIfExpired(ExamAttempt attempt) {
        if (attempt.getStatus() == AttemptStatus.IN_PROGRESS && OffsetDateTime.now().isAfter(attempt.getExpiresAt())) {
            gradeAndFinalize(attempt, AttemptStatus.AUTO_SUBMITTED);
            return true;
        }
        return false;
    }

    private void gradeAndFinalize(ExamAttempt attempt, AttemptStatus finalStatus) {
        Exam exam = attempt.getExam();
        List<ExamQuestion> examQuestions = examQuestionRepository.findByExamIdOrderByOrderIndexAsc(exam.getId());
        Map<String, Map<String, Object>> answersByQuestion = new HashMap<>();
        for (Map<String, Object> a : attempt.getAnswers()) {
            answersByQuestion.put(String.valueOf(a.get("examQuestionId")), a);
        }

        double totalEarned = 0;
        List<Map<String, Object>> enrichedAnswers = new ArrayList<>();
        for (ExamQuestion eq : examQuestions) {
            Map<String, Object> saved = answersByQuestion.get(eq.getId().toString());
            @SuppressWarnings("unchecked")
            Map<String, Object> studentAnswer = saved == null ? null : (Map<String, Object>) saved.get("answer");
            AutoGradeHelper.Result result = autoGradeHelper.autoGrade(eq.getQuestion(), studentAnswer, eq.getPoints());
            totalEarned += result.getEarned();

            Map<String, Object> enriched = new HashMap<>();
            enriched.put("examQuestionId", eq.getId().toString());
            enriched.put("answer", studentAnswer);
            enriched.put("earnedPoints", result.getEarned());
            enriched.put("autoGraded", result.isAutoGraded());
            enrichedAnswers.add(enriched);
        }

        List<ExamAttemptProctorEvent> events = proctorEventRepository.findByAttemptIdOrderByOccurredAtAsc(attempt.getId());

        attempt.setAnswers(enrichedAnswers);
        attempt.setScore(Math.round(totalEarned * 100.0) / 100.0);
        attempt.setMaxScore(exam.getTotalPoints());
        attempt.setIntegrityScore(integrityScoreHelper.compute(events));
        attempt.setStatus(finalStatus);
        attempt.setSubmittedAt(OffsetDateTime.now());
        examAttemptRepository.save(attempt);
    }

    private SubmitAttemptResponse buildSubmitResponse(ExamAttempt attempt) {
        int maxScore = attempt.getMaxScore() == null ? 0 : attempt.getMaxScore();
        double score = attempt.getScore() == null ? 0 : attempt.getScore();
        double percentage = maxScore == 0 ? 0 : Math.round((score / maxScore) * 10000) / 100.0;
        boolean passed = percentage >= attempt.getExam().getPassMark();
        return SubmitAttemptResponse.builder()
                .status(attempt.getStatus().name())
                .showResult(attempt.getExam().getShowResultToParticipant())
                .score(score)
                .maxScore(maxScore)
                .percentage(percentage)
                .passed(passed)
                .build();
    }
}
