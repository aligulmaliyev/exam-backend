package az.examapp.modules.exams.entity;

import az.examapp.common.entity.BaseEntity;
import az.examapp.common.enums.ExamStatus;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.Type;

import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "exams")
@SQLRestriction("deleted_at IS NULL")
public class Exam extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes = 60;

    @Column(name = "pass_mark", nullable = false)
    private Integer passMark = 50;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExamStatus status = ExamStatus.DRAFT;

    /** Generated at publish time; null while DRAFT. */
    @Column(name = "public_token", unique = true)
    private UUID publicToken;

    @Column(name = "shuffle_questions", nullable = false)
    private Boolean shuffleQuestions = true;

    @Column(name = "shuffle_options", nullable = false)
    private Boolean shuffleOptions = true;

    /** Same ~25-field shape as CAMPUS's ProctorConfigResponse; wired in Phase D. */
    @Type(JsonType.class)
    @Column(name = "proctor_config", columnDefinition = "jsonb")
    private Map<String, Object> proctorConfig;

    @Column(name = "show_result_to_participant", nullable = false)
    private Boolean showResultToParticipant = false;

    @Column(name = "question_count", nullable = false)
    private Integer questionCount = 0;

    @Column(name = "total_points", nullable = false)
    private Integer totalPoints = 0;
}
