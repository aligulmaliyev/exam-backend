package az.examapp.modules.exams.helper;

import az.examapp.modules.exams.dto.crud.request.ExamFilter;
import az.examapp.modules.exams.entity.Exam;
import org.springframework.data.jpa.domain.Specification;

public final class ExamSpecifications {

    private ExamSpecifications() {
    }

    public static Specification<Exam> fromFilter(ExamFilter filter) {
        return Specification
                .where(hasStatus(filter.getStatus()))
                .and(matchesSearch(filter.getSearch()));
    }

    private static Specification<Exam> hasStatus(Object status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    private static Specification<Exam> matchesSearch(String search) {
        return (root, query, cb) -> (search == null || search.isBlank())
                ? null
                : cb.like(cb.lower(root.get("title")), "%" + search.toLowerCase() + "%");
    }
}
