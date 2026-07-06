package az.examapp.modules.attempts.dto.admin.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttemptDetailResponse {
    private UUID id;
    private String participantFirstName;
    private String participantLastName;
    private String participantPhone;
    private String participantGrade;
    private String status;
    private Double score;
    private Integer maxScore;
    private Double percentage;
    private Boolean passed;
    private OffsetDateTime startedAt;
    private OffsetDateTime submittedAt;
    private Integer integrityScore;
    private Integer tabSwitchCount;
    private Integer pendingManualGrading;
    private List<AttemptQuestionReviewResponse> questions;
}
