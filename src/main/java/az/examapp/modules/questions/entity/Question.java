package az.examapp.modules.questions.entity;

import az.examapp.common.entity.BaseEntity;
import az.examapp.common.enums.Difficulty;
import az.examapp.common.enums.QuestionType;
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

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "questions")
@SQLRestriction("deleted_at IS NULL")
public class Question extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Difficulty difficulty = Difficulty.MEDIUM;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String text;

    @Column(nullable = false)
    private Integer points = 1;

    /** List of {id, text} option maps — no correctness flag exposed on read to takers. */
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private List<Map<String, Object>> options;

    /** Shape varies per QuestionType — see grading algorithm in AutoGradeHelper. */
    @Type(JsonType.class)
    @Column(name = "correct_answer", columnDefinition = "jsonb")
    private Map<String, Object> correctAnswer;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private List<String> tags;

    private String subject;

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;
}
