package az.examapp.modules.attempts.service;

import az.examapp.modules.attempts.dto.admin.request.GradeAnswerRequest;
import az.examapp.modules.attempts.dto.admin.response.AttemptDetailResponse;
import az.examapp.modules.attempts.dto.admin.response.AttemptSummaryResponse;
import az.examapp.modules.attempts.dto.admin.response.ProctorReportResponse;

import java.util.List;
import java.util.UUID;

public interface AdminAttemptService {
    List<AttemptSummaryResponse> findByExam(UUID examId);
    AttemptDetailResponse findDetail(UUID examId, UUID attemptId);
    ProctorReportResponse getProctorReport(UUID examId, UUID attemptId);
    AttemptDetailResponse gradeAnswer(UUID examId, UUID attemptId, UUID examQuestionId, GradeAnswerRequest request);
}
