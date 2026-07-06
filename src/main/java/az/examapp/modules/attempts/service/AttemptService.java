package az.examapp.modules.attempts.service;

import az.examapp.modules.attempts.dto.session.request.LogProctorEventRequest;
import az.examapp.modules.attempts.dto.session.request.SaveAnswerRequest;
import az.examapp.modules.attempts.dto.session.request.StartAttemptRequest;
import az.examapp.modules.attempts.dto.session.response.AttemptStatusResponse;
import az.examapp.modules.attempts.dto.session.response.PublicExamResponse;
import az.examapp.modules.attempts.dto.session.response.StartAttemptResponse;
import az.examapp.modules.attempts.dto.session.response.SubmitAttemptResponse;

import java.util.UUID;

public interface AttemptService {
    PublicExamResponse getPublicExam(UUID publicToken);
    StartAttemptResponse startAttempt(UUID publicToken, StartAttemptRequest request);
    void saveAnswer(UUID attemptId, SaveAnswerRequest request);
    SubmitAttemptResponse submitAttempt(UUID attemptId);
    AttemptStatusResponse getStatus(UUID attemptId);
    void logProctorEvent(UUID attemptId, LogProctorEventRequest request);
}
