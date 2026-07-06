package az.examapp.modules.dashboard.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeStatResponse {
    private String grade;
    private long attemptCount;
    private double averagePercentage;
    private double passRate;
}
