package az.examapp.modules.dashboard.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsResponse {
    private long questionCount;
    private long totalExams;
    private long draftExams;
    private long publishedExams;
    private long closedExams;
    private long totalAttempts;
    private long submittedAttempts;
    private double overallAveragePercentage;
    private double overallPassRate;
    private List<GradeStatResponse> gradeStats;
}
