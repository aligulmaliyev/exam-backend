package az.examapp.modules.attempts.helper;

import az.examapp.common.enums.QuestionType;
import az.examapp.modules.attempts.dto.session.response.AttemptQuestionResponse;
import az.examapp.modules.exams.entity.Exam;
import az.examapp.modules.exams.entity.ExamQuestion;
import az.examapp.modules.questions.entity.Question;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Builds the sanitized, taker-facing question list for an attempt. Shuffling is
 * deterministic (seeded by the attempt's own UUID) so the same attempt always
 * re-renders the same order on refresh/resume, without needing to persist a snapshot.
 */
@Component
public class AttemptSessionHelper {

    public List<AttemptQuestionResponse> buildQuestions(Exam exam, List<ExamQuestion> examQuestions, UUID attemptId) {
        Random random = new Random(attemptId.getMostSignificantBits());

        List<ExamQuestion> ordered = new ArrayList<>(examQuestions);
        if (Boolean.TRUE.equals(exam.getShuffleQuestions())) {
            shuffle(ordered, random);
        }

        List<AttemptQuestionResponse> result = new ArrayList<>();
        for (ExamQuestion eq : ordered) {
            Question question = eq.getQuestion();
            List<Map<String, Object>> options = question.getOptions();
            if (options != null && Boolean.TRUE.equals(exam.getShuffleOptions())) {
                options = new ArrayList<>(options);
                shuffle(options, random);
            }

            AttemptQuestionResponse.AttemptQuestionResponseBuilder builder = AttemptQuestionResponse.builder()
                    .examQuestionId(eq.getId())
                    .type(question.getType())
                    .text(question.getText())
                    .points(eq.getPoints())
                    .options(options);

            if (question.getType() == QuestionType.MATCHING) {
                buildMatchingColumns(question, random, builder);
            }

            result.add(builder.build());
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private void buildMatchingColumns(Question question, Random random, AttemptQuestionResponse.AttemptQuestionResponseBuilder builder) {
        Map<String, Object> correctAnswer = question.getCorrectAnswer();
        List<Map<String, Object>> pairs = correctAnswer == null
                ? List.of()
                : (List<Map<String, Object>>) correctAnswer.getOrDefault("pairs", List.of());

        List<String> distractors = correctAnswer == null
                ? List.of()
                : (List<String>) correctAnswer.getOrDefault("distractors", List.of());

        List<String> left = pairs.stream().map(p -> String.valueOf(p.get("left"))).toList();
        List<String> right = new ArrayList<>(pairs.stream().map(p -> String.valueOf(p.get("right"))).toList());
        right.addAll(distractors);
        shuffle(right, random);

        builder.matchingLeftItems(left).matchingRightItems(right);
    }

    private <T> void shuffle(List<T> list, Random random) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            T tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
        }
    }
}
