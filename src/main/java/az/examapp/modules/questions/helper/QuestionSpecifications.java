package az.examapp.modules.questions.helper;

import az.examapp.modules.questions.dto.crud.request.QuestionFilter;
import az.examapp.modules.questions.entity.Question;
import org.springframework.data.jpa.domain.Specification;

public final class QuestionSpecifications {

    private QuestionSpecifications() {
    }

    public static Specification<Question> fromFilter(QuestionFilter filter) {
        return Specification
                .where(hasType(filter.getType()))
                .and(hasDifficulty(filter.getDifficulty()))
                .and(hasSubject(filter.getSubject()))
                .and(matchesSearch(filter.getSearch()));
    }

    private static Specification<Question> hasType(Object type) {
        return (root, query, cb) -> type == null ? null : cb.equal(root.get("type"), type);
    }

    private static Specification<Question> hasDifficulty(Object difficulty) {
        return (root, query, cb) -> difficulty == null ? null : cb.equal(root.get("difficulty"), difficulty);
    }

    private static Specification<Question> hasSubject(String subject) {
        return (root, query, cb) -> (subject == null || subject.isBlank())
                ? null
                : cb.equal(cb.lower(root.get("subject")), subject.toLowerCase());
    }

    private static Specification<Question> matchesSearch(String search) {
        return (root, query, cb) -> (search == null || search.isBlank())
                ? null
                : cb.like(cb.lower(root.get("text")), "%" + search.toLowerCase() + "%");
    }
}
