package az.examapp.modules.attempts.helper;

import az.examapp.modules.attempts.entity.ExamAttemptProctorEvent;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Server-side, tamper-resistant integrity score: 100 minus severity-weighted
 * deductions for every recorded proctor event. Computed here (not trusted from
 * the client) at submit time, from the attempt's own persisted event log.
 */
@Component
public class IntegrityScoreHelper {

    public int compute(List<ExamAttemptProctorEvent> events) {
        int score = 100;
        for (ExamAttemptProctorEvent event : events) {
            score -= switch (event.getSeverity()) {
                case "critical" -> 25;
                case "high" -> 15;
                case "medium" -> 5;
                case "low" -> 2;
                default -> 0;
            };
        }
        return Math.max(0, Math.min(100, score));
    }
}
