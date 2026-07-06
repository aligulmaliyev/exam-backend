package az.examapp.modules.attempts.controller;

import az.examapp.common.response.ApiResponse;
import az.examapp.modules.attempts.dto.admin.request.GradeAnswerRequest;
import az.examapp.modules.attempts.dto.admin.response.AttemptDetailResponse;
import az.examapp.modules.attempts.dto.admin.response.AttemptSummaryResponse;
import az.examapp.modules.attempts.dto.admin.response.ProctorReportResponse;
import az.examapp.modules.attempts.service.AdminAttemptService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Admin Attempts")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/admin/exams/{examId}/attempts")
@RequiredArgsConstructor
public class AdminAttemptController {

    private final AdminAttemptService adminAttemptService;

    @GetMapping
    public ApiResponse<List<AttemptSummaryResponse>> findByExam(@PathVariable UUID examId) {
        return ApiResponse.ok(adminAttemptService.findByExam(examId));
    }

    @GetMapping("/{attemptId}")
    public ApiResponse<AttemptDetailResponse> findDetail(@PathVariable UUID examId, @PathVariable UUID attemptId) {
        return ApiResponse.ok(adminAttemptService.findDetail(examId, attemptId));
    }

    @GetMapping("/{attemptId}/proctor-report")
    public ApiResponse<ProctorReportResponse> getProctorReport(@PathVariable UUID examId, @PathVariable UUID attemptId) {
        return ApiResponse.ok(adminAttemptService.getProctorReport(examId, attemptId));
    }

    @PutMapping("/{attemptId}/questions/{examQuestionId}/grade")
    public ApiResponse<AttemptDetailResponse> gradeAnswer(
            @PathVariable UUID examId,
            @PathVariable UUID attemptId,
            @PathVariable UUID examQuestionId,
            @Valid @RequestBody GradeAnswerRequest request
    ) {
        return ApiResponse.ok(adminAttemptService.gradeAnswer(examId, attemptId, examQuestionId, request));
    }
}
