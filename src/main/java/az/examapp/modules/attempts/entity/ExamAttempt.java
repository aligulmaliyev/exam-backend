package az.examapp.modules.attempts.entity;

import az.examapp.common.entity.BaseEntity;
import az.examapp.modules.attempts.enums.AttemptStatus;
import az.examapp.modules.exams.entity.Exam;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.Type;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * An anonymous exam-taking session. There is no participant User/identity —
 * the taker's name/phone/grade are captured inline, 1:1 with this attempt.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "exam_attempts")
@SQLRestriction("deleted_at IS NULL")
public class ExamAttempt extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @Column(name = "participant_first_name", nullable = false)
    private String participantFirstName;

    @Column(name = "participant_last_name", nullable = false)
    private String participantLastName;

    @Column(name = "participant_phone", nullable = false)
    private String participantPhone;

    @Column(name = "participant_grade", nullable = false)
    private String participantGrade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttemptStatus status = AttemptStatus.IN_PROGRESS;

    @Column(name = "started_at", nullable = false)
    private OffsetDateTime startedAt;

    @Column(name = "submitted_at")
    private OffsetDateTime submittedAt;

    @Column(name = "expires_at", nullable = false)
    private OffsetDateTime expiresAt;

    private Double score;

    @Column(name = "max_score")
    private Integer maxScore;

    @Column(name = "integrity_score")
    private Integer integrityScore;

    /** Per-question answers: {examQuestionId, answer, flagged, earnedPoints, autoGraded}. */
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private List<Map<String, Object>> answers;

    @Column(name = "tab_switch_count", nullable = false)
    private Integer tabSwitchCount = 0;
}
