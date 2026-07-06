package az.examapp.modules.attempts.controller;

import az.examapp.common.response.ApiResponse;
import az.examapp.modules.attempts.dto.session.request.StartAttemptRequest;
import az.examapp.modules.attempts.dto.session.response.PublicExamResponse;
import az.examapp.modules.attempts.dto.session.response.StartAttemptResponse;
import az.examapp.modules.attempts.service.AttemptService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Public Exam")
@RestController
@RequestMapping("/public/exams")
@RequiredArgsConstructor
public class PublicExamController {

    private final AttemptService attemptService;

    @GetMapping("/{publicToken}")
    public ApiResponse<PublicExamResponse> getExam(@PathVariable UUID publicToken) {
        return ApiResponse.ok(attemptService.getPublicExam(publicToken));
    }

    @PostMapping("/{publicToken}/attempts")
    public ApiResponse<StartAttemptResponse> startAttempt(
            @PathVariable UUID publicToken,
            @Valid @RequestBody StartAttemptRequest request
    ) {
        return ApiResponse.ok(attemptService.startAttempt(publicToken, request));
    }
}
