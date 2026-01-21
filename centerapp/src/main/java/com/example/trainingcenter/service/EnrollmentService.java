package com.example.trainingcenter.service;

import com.example.trainingcenter.entity.Course;
import com.example.trainingcenter.entity.Enrollment;
import com.example.trainingcenter.entity.EnrollmentStatus;
import com.example.trainingcenter.entity.Student;
import com.example.trainingcenter.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final NotificationService notificationService;

    public java.util.List<Enrollment> getPendingEnrollments() {
        return enrollmentRepository.findByStatus(EnrollmentStatus.PENDING);
    }

    @Transactional
    public Enrollment enrollStudent(Student student, Course course) {
        // Check if already enrolled
        boolean exists = enrollmentRepository.findByStudentId(student.getId()).stream()
                .anyMatch(e -> e.getCourse().getId().equals(course.getId()));

        if (exists) {
            throw new RuntimeException("Déjà inscrit à ce cours");
        }

        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .status(EnrollmentStatus.APPROVED)
                .build();

        Enrollment saved = enrollmentRepository.save(enrollment);

        // Notify Student
        notificationService.sendEnrollmentEmail(
                student.getUser().getEmail(),
                course.getTitle());

        // Notify Trainer
        if (course.getTrainer() != null) {
            notificationService.notifyTrainerOnEnrollment(
                    course.getTrainer().getUser().getEmail(),
                    student.getUser().getFirstName() + " " + student.getUser().getLastName(),
                    course.getTitle());
        }

        return saved;
    }
}
