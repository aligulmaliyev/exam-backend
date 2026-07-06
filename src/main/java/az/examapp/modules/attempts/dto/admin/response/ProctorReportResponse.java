package az.examapp.modules.attempts.dto.admin.response;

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
public class ProctorReportResponse {
    private Integer integrityScore;
    private Integer tabSwitchCount;
    private Integer copyAttemptCount;
    private Integer flagCount;
    private List<String> suspiciousBehaviors;
    private List<ProctorEventResponse> events;
}
