package az.examapp.modules.attempts.helper;

import az.examapp.common.enums.QuestionType;
import az.examapp.modules.questions.entity.Question;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Auto-grading algorithm, one branch per QuestionType. Mirrors the reference
 * implementation's per-type scoring rules: MCQ/TRUE_FALSE/MULTI_SELECT/ORDERING
 * are all-or-nothing; FILL_BLANK/MATCHING split points evenly with partial credit;
 * SHORT_ANSWER/ESSAY are never auto-graded.
 */
@Component
public class AutoGradeHelper {

    @Getter
    @AllArgsConstructor
    public static class Result {
        private final double earned;
        private final boolean autoGraded;
    }

    @SuppressWarnings("unchecked")
    public Result autoGrade(Question question, Map<String, Object> studentAnswer, int points) {
        boolean manuallyGradedType = question.getType() == QuestionType.SHORT_ANSWER
                || question.getType() == QuestionType.ESSAY;
        if (studentAnswer == null || studentAnswer.isEmpty()) {
            return new Result(0, !manuallyGradedType);
        }
        Map<String, Object> correct = question.getCorrectAnswer();
        if (correct == null) {
            return new Result(0, false);
        }

        return switch (question.getType()) {
            case MCQ -> {
                Object correctId = correct.get("correctOptionId");
                Object givenId = studentAnswer.get("selectedOptionId");
                yield new Result(equalsAsString(correctId, givenId) ? points : 0, true);
            }
            case TRUE_FALSE -> {
                Object correctValue = correct.get("correct");
                Object givenValue = studentAnswer.get("value");
                yield new Result(equalsAsString(correctValue, givenValue) ? points : 0, true);
            }
            case MULTI_SELECT -> {
                Set<String> correctIds = toStringSet(correct.get("correctOptionIds"));
                Set<String> givenIds = toStringSet(studentAnswer.get("selectedOptionIds"));
                yield new Result(correctIds.equals(givenIds) ? points : 0, true);
            }
            case ORDERING -> {
                List<Object> correctOrder = (List<Object>) correct.getOrDefault("correctOrder", List.of());
                List<Object> givenOrder = (List<Object>) studentAnswer.getOrDefault("order", List.of());
                boolean matches = correctOrder.size() == givenOrder.size()
                        && toStringList(correctOrder).equals(toStringList(givenOrder));
                yield new Result(matches ? points : 0, true);
            }
            case FILL_BLANK -> {
                List<Map<String, Object>> blanks = (List<Map<String, Object>>) correct.getOrDefault("blanks", List.of());
                List<Map<String, Object>> givenBlanks = (List<Map<String, Object>>) studentAnswer.getOrDefault("blanks", List.of());
                if (blanks.isEmpty()) yield new Result(0, true);
                double perBlank = (double) points / blanks.size();
                double earned = 0;
                for (Map<String, Object> blank : blanks) {
                    int index = ((Number) blank.get("index")).intValue();
                    boolean caseSensitive = Boolean.TRUE.equals(blank.get("caseSensitive"));
                    List<String> acceptable = toStringList((List<Object>) blank.getOrDefault("answers", List.of()));
                    String given = givenBlanks.stream()
                            .filter(b -> ((Number) b.get("index")).intValue() == index)
                            .map(b -> String.valueOf(b.get("value")))
                            .findFirst().orElse(null);
                    if (given == null) continue;
                    String trimmedGiven = given.trim();
                    boolean matched = caseSensitive
                            ? acceptable.stream().anyMatch(a -> a.equals(trimmedGiven))
                            : acceptable.stream().anyMatch(a -> a.equalsIgnoreCase(trimmedGiven));
                    if (matched) {
                        earned += perBlank;
                    }
                }
                yield new Result(Math.round(earned * 100.0) / 100.0, true);
            }
            case MATCHING -> {
                List<Map<String, Object>> pairs = (List<Map<String, Object>>) correct.getOrDefault("pairs", List.of());
                List<Map<String, Object>> givenPairs = (List<Map<String, Object>>) studentAnswer.getOrDefault("pairs", List.of());
                if (pairs.isEmpty()) yield new Result(0, true);
                double perPair = (double) points / pairs.size();
                double earned = 0;
                for (Map<String, Object> pair : pairs) {
                    String left = String.valueOf(pair.get("left"));
                    String right = String.valueOf(pair.get("right"));
                    boolean matched = givenPairs.stream().anyMatch(p ->
                            left.equals(String.valueOf(p.get("left"))) && right.equals(String.valueOf(p.get("right"))));
                    if (matched) earned += perPair;
                }
                yield new Result(Math.round(earned * 100.0) / 100.0, true);
            }
            case SHORT_ANSWER, ESSAY -> new Result(0, false);
        };
    }

    private boolean equalsAsString(Object a, Object b) {
        if (a == null || b == null) return false;
        return String.valueOf(a).equalsIgnoreCase(String.valueOf(b));
    }

    @SuppressWarnings("unchecked")
    private Set<String> toStringSet(Object value) {
        if (!(value instanceof List<?> list)) return new HashSet<>();
        return new HashSet<>(toStringList((List<Object>) list));
    }

    private List<String> toStringList(List<Object> list) {
        return list.stream().map(String::valueOf).toList();
    }
}
