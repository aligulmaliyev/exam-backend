package az.examapp.modules.exams.repository;

import az.examapp.common.enums.ExamStatus;
import az.examapp.modules.exams.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface ExamRepository extends JpaRepository<Exam, UUID>, JpaSpecificationExecutor<Exam> {
    Optional<Exam> findByPublicToken(UUID publicToken);
    long countByStatus(ExamStatus status);
}
