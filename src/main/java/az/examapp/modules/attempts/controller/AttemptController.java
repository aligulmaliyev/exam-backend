package az.examapp.modules.attempts.controller;

import az.examapp.common.response.ApiResponse;
import az.examapp.modules.attempts.dto.session.request.LogProctorEventRequest;
import az.examapp.modules.attempts.dto.session.request.SaveAnswerRequest;
import az.examapp.modules.attempts.dto.session.response.AttemptStatusResponse;
import az.examapp.modules.attempts.dto.session.response.SubmitAttemptResponse;
import az.examapp.modules.attempts.service.AttemptService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Every endpoint here is guarded not by admin JWT but by {@code AttemptAuthFilter},
 * which validates a short-lived attempt-scoped token issued at start-attempt time
 * and cross-checks it against the {attemptId} path variable.
 */
@Tag(name = "Public Attempt")
@RestController
@RequestMapping("/public/attempts")
@RequiredArgsConstructor
public class AttemptController {

    private final AttemptService attemptService;

    @PutMapping("/{attemptId}/answers")
    public ApiResponse<Void> saveAnswer(@PathVariable UUID attemptId, @Valid @RequestBody SaveAnswerRequest request) {
        attemptService.saveAnswer(attemptId, request);
        return ApiResponse.ok(null);
    }

    @PostMapping("/{attemptId}/submit")
    public ApiResponse<SubmitAttemptResponse> submit(@PathVariable UUID attemptId) {
        return ApiResponse.ok(attemptService.submitAttempt(attemptId));
    }

    @GetMapping("/{attemptId}/status")
    public ApiResponse<AttemptStatusResponse> status(@PathVariable UUID attemptId) {
        return ApiResponse.ok(attemptService.getStatus(attemptId));
    }

    @PostMapping("/{attemptId}/proctor-events")
    public ApiResponse<Void> logProctorEvent(@PathVariable UUID attemptId, @Valid @RequestBody LogProctorEventRequest request) {
        attemptService.logProctorEvent(attemptId, request);
        return ApiResponse.ok(null);
    }
}
