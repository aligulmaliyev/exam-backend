package az.examapp.modules.dashboard.service.impl;

import az.examapp.common.enums.ExamStatus;
import az.examapp.modules.attempts.entity.ExamAttempt;
import az.examapp.modules.attempts.enums.AttemptStatus;
import az.examapp.modules.attempts.repository.ExamAttemptRepository;
import az.examapp.modules.dashboard.dto.response.DashboardStatsResponse;
import az.examapp.modules.dashboard.dto.response.GradeStatResponse;
import az.examapp.modules.dashboard.service.DashboardService;
import az.examapp.modules.exams.repository.ExamRepository;
import az.examapp.modules.questions.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final QuestionRepository questionRepository;
    private final ExamRepository examRepository;
    private final ExamAttemptRepository examAttemptRepository;

    @Override
    public DashboardStatsResponse getStats() {
        long questionCount = questionRepository.count();
        long totalExams = examRepository.count();
        long draftExams = examRepository.countByStatus(ExamStatus.DRAFT);
        long publishedExams = examRepository.countByStatus(ExamStatus.PUBLISHED);
        long closedExams = examRepository.countByStatus(ExamStatus.CLOSED);
        long totalAttempts = examAttemptRepository.count();

        List<ExamAttempt> finished = examAttemptRepository.findByStatusInWithExam(
                List.of(AttemptStatus.SUBMITTED, AttemptStatus.AUTO_SUBMITTED));

        double sumPercentage = 0;
        long passedCount = 0;
        long gradedCount = 0;
        Map<String, List<Double>> percentagesByGrade = new LinkedHashMap<>();
        Map<String, Long> passedByGrade = new LinkedHashMap<>();

        for (ExamAttempt attempt : finished) {
            if (attempt.getScore() == null || attempt.getMaxScore() == null || attempt.getMaxScore() == 0) continue;
            double percentage = Math.round((attempt.getScore() / attempt.getMaxScore()) * 10000) / 100.0;
            boolean passed = percentage >= attempt.getExam().getPassMark();

            sumPercentage += percentage;
            gradedCount++;
            if (passed) passedCount++;

            String grade = attempt.getParticipantGrade();
            percentagesByGrade.computeIfAbsent(grade, k -> new ArrayList<>()).add(percentage);
            if (passed) passedByGrade.merge(grade, 1L, Long::sum);
        }

        double overallAveragePercentage = gradedCount == 0 ? 0 : Math.round(sumPercentage / gradedCount * 100.0) / 100.0;
        double overallPassRate = gradedCount == 0 ? 0 : Math.round((double) passedCount / gradedCount * 10000) / 100.0;

        List<GradeStatResponse> gradeStats = percentagesByGrade.entrySet().stream()
                .map(entry -> {
                    String grade = entry.getKey();
                    List<Double> percentages = entry.getValue();
                    double avg = percentages.stream().mapToDouble(Double::doubleValue).average().orElse(0);
                    long passed = passedByGrade.getOrDefault(grade, 0L);
                    double passRate = percentages.isEmpty() ? 0 : (double) passed / percentages.size() * 100.0;
                    return GradeStatResponse.builder()
                            .grade(grade)
                            .attemptCount(percentages.size())
                            .averagePercentage(Math.round(avg * 100.0) / 100.0)
                            .passRate(Math.round(passRate * 100.0) / 100.0)
                            .build();
                })
                .sorted(Comparator.comparing(GradeStatResponse::getGrade))
                .toList();

        return DashboardStatsResponse.builder()
                .questionCount(questionCount)
                .totalExams(totalExams)
                .draftExams(draftExams)
                .publishedExams(publishedExams)
                .closedExams(closedExams)
                .totalAttempts(totalAttempts)
                .submittedAttempts(finished.size())
                .overallAveragePercentage(overallAveragePercentage)
                .overallPassRate(overallPassRate)
                .gradeStats(gradeStats)
                .build();
    }
}
