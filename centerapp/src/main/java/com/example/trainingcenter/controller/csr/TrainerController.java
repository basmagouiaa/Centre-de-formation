package com.example.trainingcenter.controller.csr;

import com.example.trainingcenter.entity.Course;
import com.example.trainingcenter.entity.Enrollment;
import com.example.trainingcenter.entity.Grade;
import com.example.trainingcenter.entity.Trainer;
import com.example.trainingcenter.repository.CourseRepository;
import com.example.trainingcenter.repository.EnrollmentRepository;
import com.example.trainingcenter.repository.TrainerRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/trainer")
public class TrainerController {

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private com.example.trainingcenter.service.StatsService statsService;

    @Autowired
    private com.example.trainingcenter.service.NotificationService notificationService;

    private Trainer getCurrentTrainer() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return trainerRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Trainer not found for user: " + email));
    }

    @GetMapping("/profile")
    public ResponseEntity<Trainer> getProfile() {
        return ResponseEntity.ok(getCurrentTrainer());
    }

    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getCourses() {
        Trainer trainer = getCurrentTrainer();
        List<Course> courses = courseRepository.findByTrainerId(trainer.getId());
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/courses/{courseId}/enrollments")
    public ResponseEntity<List<Enrollment>> getCourseEnrollments(@PathVariable Long courseId) {
        // Verify the course belongs to the trainer
        Trainer trainer = getCurrentTrainer();
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (!course.getTrainer().getId().equals(trainer.getId())) {
            return ResponseEntity.status(403).build();
        }

        // Return all enrollments for this course
        return ResponseEntity.ok(enrollmentRepository.findByCourseId(courseId));
    }

    @GetMapping("/courses/stats/success-rates")
    public ResponseEntity<java.util.Map<Long, Double>> getAllSuccessRates() {
        Trainer trainer = getCurrentTrainer();
        List<Course> courses = courseRepository.findByTrainerId(trainer.getId());
        java.util.Map<Long, Double> stats = new java.util.HashMap<>();
        for (Course course : courses) {
            stats.put(course.getId(), statsService.calculateCourseSuccessRate(course.getId()));
        }
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/courses/{courseId}/stats/success-rate")
    public ResponseEntity<Double> getCourseSuccessRate(@PathVariable Long courseId) {
        Trainer trainer = getCurrentTrainer();
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (!course.getTrainer().getId().equals(trainer.getId())) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(statsService.calculateCourseSuccessRate(courseId));
    }

    @PostMapping("/enrollments/{enrollmentId}/grade")
    @Transactional
    public ResponseEntity<?> submitGrade(
            @PathVariable Long enrollmentId,
            @RequestBody GradeRequest request) {

        try {
            System.out.println("Submitting grade for enrollment: " + enrollmentId + ", value: " + request.getValue());

            if (request.getValue() == null) {
                return ResponseEntity.badRequest().body("Grade value is required");
            }

            Trainer trainer = getCurrentTrainer();
            Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                    .orElseThrow(() -> new RuntimeException("Enrollment not found"));

            // Security check: course must belong to trainer
            if (!enrollment.getCourse().getTrainer().getId().equals(trainer.getId())) {
                return ResponseEntity.status(403).build();
            }

            Grade grade = enrollment.getGrade();
            if (grade == null) {
                grade = Grade.builder()
                        .gradeValue(request.getValue())
                        .remark(request.getRemark())
                        .enrollment(enrollment)
                        .build();
                enrollment.setGrade(grade);
            } else {
                grade.setGradeValue(request.getValue());
                grade.setRemark(request.getRemark());
            }

            // Save enrollment (cascades to grade)
            Enrollment saved = enrollmentRepository.save(enrollment);
            System.out.println("Grade saved successfully for enrollment: " + enrollmentId);

            // Notify Student
            try {
                notificationService.sendGradingEmail(
                        saved.getStudent().getUser().getEmail(),
                        saved.getCourse().getTitle(),
                        request.getValue());
            } catch (Exception e) {
                System.err.println("Failed to send email: " + e.getMessage());
                e.printStackTrace();
            }

            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            System.err.println("Error processing submitGrade: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error processing grade: " + e.getMessage());
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GradeRequest {
        private Double value;
        private String remark;
    }
}
