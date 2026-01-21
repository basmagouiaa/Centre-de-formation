package com.example.trainingcenter.service;

import com.example.trainingcenter.entity.Enrollment;
import com.example.trainingcenter.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final EnrollmentRepository enrollmentRepository;

    /**
     * Calculates the GPA (Moyenne Générale) for a student.
     */
    public Double calculateStudentGPA(Long studentId) {
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        return enrollments.stream()
                .filter(e -> e.getGrade() != null && e.getGrade().getGradeValue() != null)
                .mapToDouble(e -> e.getGrade().getGradeValue())
                .average()
                .orElse(0.0);
    }

    /**
     * Calculates the success rate for a course.
     */
    public Double calculateCourseSuccessRate(Long courseId) {
        List<Enrollment> enrollments = enrollmentRepository.findByCourseId(courseId);
        if (enrollments.isEmpty())
            return 0.0;

        long successes = enrollments.stream()
                .filter(e -> e.getGrade() != null && e.getGrade().getGradeValue() != null
                        && e.getGrade().getGradeValue() >= 10.0)
                .count();

        return (double) successes / enrollments.size() * 100.0;
    }

    /**
     * Finds the most followed courses (top 5).
     */
    public Map<String, Long> getMostFollowedCourses() {
        return enrollmentRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        e -> e.getCourse().getTitle(),
                        Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue));
    }
}
