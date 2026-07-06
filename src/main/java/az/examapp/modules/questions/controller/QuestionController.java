package az.examapp.modules.questions.controller;

import az.examapp.common.enums.Difficulty;
import az.examapp.common.enums.QuestionType;
import az.examapp.common.response.ApiResponse;
import az.examapp.common.response.PageResponse;
import az.examapp.modules.questions.dto.crud.request.CreateQuestionRequest;
import az.examapp.modules.questions.dto.crud.request.QuestionFilter;
import az.examapp.modules.questions.dto.crud.request.UpdateQuestionRequest;
import az.examapp.modules.questions.dto.crud.response.QuestionResponse;
import az.examapp.modules.questions.service.QuestionService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Admin Questions")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/admin/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @PostMapping
    public ApiResponse<QuestionResponse> create(@Valid @RequestBody CreateQuestionRequest request) {
        return ApiResponse.ok(questionService.create(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<QuestionResponse> findById(@PathVariable UUID id) {
        return ApiResponse.ok(questionService.findById(id));
    }

    @GetMapping
    public ApiResponse<PageResponse<QuestionResponse>> findAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) QuestionType type,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String search
    ) {
        int safeLimit = Math.min(limit, 100);
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), safeLimit, Sort.by("createdAt").descending());
        QuestionFilter filter = QuestionFilter.builder()
                .type(type).difficulty(difficulty).subject(subject).search(search)
                .build();
        return ApiResponse.ok(questionService.findAll(filter, pageable));
    }

    @PutMapping("/{id}")
    public ApiResponse<QuestionResponse> update(@PathVariable UUID id, @Valid @RequestBody UpdateQuestionRequest request) {
        return ApiResponse.ok(questionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable UUID id) {
        questionService.delete(id);
        return ApiResponse.ok(null);
    }
}
