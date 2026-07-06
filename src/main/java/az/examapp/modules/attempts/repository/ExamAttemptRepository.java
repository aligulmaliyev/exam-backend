package az.examapp.modules.attempts.repository;

import az.examapp.modules.attempts.entity.ExamAttempt;
import az.examapp.modules.attempts.enums.AttemptStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, UUID> {
    List<ExamAttempt> findByExamIdOrderByStartedAtDesc(UUID examId);
    long countByExamId(UUID examId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from ExamAttempt a where a.id = :id")
    Optional<ExamAttempt> findByIdWithLock(UUID id);

    @Query("select a from ExamAttempt a join fetch a.exam where a.status in :statuses")
    List<ExamAttempt> findByStatusInWithExam(List<AttemptStatus> statuses);
}
