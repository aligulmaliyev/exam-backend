package az.examapp.modules.attempts.repository;

import az.examapp.modules.attempts.entity.ExamAttemptProctorEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ExamAttemptProctorEventRepository extends JpaRepository<ExamAttemptProctorEvent, UUID> {
    List<ExamAttemptProctorEvent> findByAttemptIdOrderByOccurredAtAsc(UUID attemptId);
    long countByAttemptIdAndType(UUID attemptId, String type);
}
