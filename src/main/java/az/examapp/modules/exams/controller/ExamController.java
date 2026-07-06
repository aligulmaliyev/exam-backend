package az.examapp.modules.exams.controller;

import az.examapp.common.enums.ExamStatus;
import az.examapp.common.response.ApiResponse;
import az.examapp.common.response.PageResponse;
import az.examapp.modules.exams.dto.crud.request.CreateExamRequest;
import az.examapp.modules.exams.dto.crud.request.ExamFilter;
import az.examapp.modules.exams.dto.crud.request.UpdateExamRequest;
import az.examapp.modules.exams.dto.crud.response.ExamDetailResponse;
import az.examapp.modules.exams.dto.crud.response.ExamResponse;
import az.examapp.modules.exams.service.ExamService;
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

@Tag(name = "Admin Exams")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/admin/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @PostMapping
    public ApiResponse<ExamDetailResponse> create(@Valid @RequestBody CreateExamRequest request) {
        return ApiResponse.ok(examService.create(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<ExamDetailResponse> findById(@PathVariable UUID id) {
        return ApiResponse.ok(examService.findById(id));
    }

    @GetMapping
    public ApiResponse<PageResponse<ExamResponse>> findAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) ExamStatus status,
            @RequestParam(required = false) String search
    ) {
        int safeLimit = Math.min(limit, 100);
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), safeLimit, Sort.by("createdAt").descending());
        ExamFilter filter = ExamFilter.builder().status(status).search(search).build();
        return ApiResponse.ok(examService.findAll(filter, pageable));
    }

    @PutMapping("/{id}")
    public ApiResponse<ExamDetailResponse> update(@PathVariable UUID id, @Valid @RequestBody UpdateExamRequest request) {
        return ApiResponse.ok(examService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable UUID id) {
        examService.delete(id);
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/publish")
    public ApiResponse<ExamDetailResponse> publish(@PathVariable UUID id) {
        return ApiResponse.ok(examService.publish(id));
    }

    @PostMapping("/{id}/close")
    public ApiResponse<ExamDetailResponse> close(@PathVariable UUID id) {
        return ApiResponse.ok(examService.close(id));
    }

    @PostMapping("/{id}/reopen")
    public ApiResponse<ExamDetailResponse> reopen(@PathVariable UUID id) {
        return ApiResponse.ok(examService.reopen(id));
    }

    @PostMapping("/{id}/duplicate")
    public ApiResponse<ExamDetailResponse> duplicate(@PathVariable UUID id) {
        return ApiResponse.ok(examService.duplicate(id));
    }
}
