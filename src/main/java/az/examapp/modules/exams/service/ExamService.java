package az.examapp.modules.exams.service;

import az.examapp.common.response.PageResponse;
import az.examapp.modules.exams.dto.crud.request.CreateExamRequest;
import az.examapp.modules.exams.dto.crud.request.ExamFilter;
import az.examapp.modules.exams.dto.crud.request.UpdateExamRequest;
import az.examapp.modules.exams.dto.crud.response.ExamDetailResponse;
import az.examapp.modules.exams.dto.crud.response.ExamResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ExamService {
    ExamDetailResponse create(CreateExamRequest request);
    ExamDetailResponse update(UUID id, UpdateExamRequest request);
    ExamDetailResponse findById(UUID id);
    PageResponse<ExamResponse> findAll(ExamFilter filter, Pageable pageable);
    void delete(UUID id);
    ExamDetailResponse publish(UUID id);
    ExamDetailResponse close(UUID id);
    ExamDetailResponse reopen(UUID id);
    ExamDetailResponse duplicate(UUID id);
}
