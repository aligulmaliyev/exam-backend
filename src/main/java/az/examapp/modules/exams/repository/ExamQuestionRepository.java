package az.examapp.modules.exams.repository;

import az.examapp.modules.exams.entity.ExamQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ExamQuestionRepository extends JpaRepository<ExamQuestion, UUID> {
    List<ExamQuestion> findByExamIdOrderByOrderIndexAsc(UUID examId);
    void deleteByExamId(UUID examId);
}
