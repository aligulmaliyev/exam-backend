package az.examapp.modules.attempts.dto.session.response;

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
public class SubmitAttemptResponse {
    private String status;
    private Boolean showResult;
    private Double score;
    private Integer maxScore;
    private Double percentage;
    private Boolean passed;
}
