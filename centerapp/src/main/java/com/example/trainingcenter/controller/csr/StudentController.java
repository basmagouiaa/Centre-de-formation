package com.example.trainingcenter.controller.csr;

import com.example.trainingcenter.entity.Course;
import com.example.trainingcenter.entity.Enrollment;
import com.example.trainingcenter.entity.Student;
import com.example.trainingcenter.repository.EnrollmentRepository;
import com.example.trainingcenter.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final com.example.trainingcenter.repository.ScheduleRepository scheduleRepository;
    private final com.example.trainingcenter.service.StatsService statsService;
    private final com.example.trainingcenter.service.ReportingService reportingService;
    private final com.example.trainingcenter.service.EnrollmentService enrollmentService;
    private final com.example.trainingcenter.repository.CourseRepository courseRepository;

    private Student getCurrentStudent(Authentication authentication) {
        String email = authentication.getName();
        return studentRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found for user: " + email));
    }

    @GetMapping("/profile")
    public ResponseEntity<Student> getProfile(Authentication authentication) {
        return ResponseEntity.ok(getCurrentStudent(authentication));
    }

    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getCourses(Authentication authentication) {
        Student student = getCurrentStudent(authentication);
        // Assuming courses are linked via Group.
        // Student -> Group -> Courses
        if (student.getGroup() != null) {
            return ResponseEntity.ok(student.getGroup().getCourses());
        }
        return ResponseEntity.ok(List.of());
    }

    @GetMapping("/enrollments")
    public ResponseEntity<List<Enrollment>> getEnrollments(Authentication authentication) {
        Student student = getCurrentStudent(authentication);
        return ResponseEntity.ok(student.getEnrollments());
    }

    @GetMapping("/schedule")
    public ResponseEntity<List<com.example.trainingcenter.entity.Schedule>> getSchedule(Authentication authentication) {
        Student student = getCurrentStudent(authentication);
        if (student.getGroup() != null) {
            return ResponseEntity.ok(scheduleRepository.findByGroupId(student.getGroup().getId()));
        }
        return ResponseEntity.ok(List.of());
    }

    @GetMapping("/stats/gpa")
    public ResponseEntity<Double> getGPA(Authentication authentication) {
        Student student = getCurrentStudent(authentication);
        return ResponseEntity.ok(statsService.calculateStudentGPA(student.getId()));
    }

    @GetMapping("/report")
    public ResponseEntity<byte[]> getReport(Authentication authentication) {
        Student student = getCurrentStudent(authentication);
        byte[] pdf = reportingService.generateStudentReport(student.getId());

        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report.pdf")
                .header(org.springframework.http.HttpHeaders.CONTENT_TYPE, "application/pdf")
                .body(pdf);
    }

    @PostMapping("/courses/{courseId}/enroll")
    public ResponseEntity<com.example.trainingcenter.entity.Enrollment> enrollInCourse(
            @PathVariable Long courseId,
            Authentication authentication) {
        Student student = getCurrentStudent(authentication);
        com.example.trainingcenter.entity.Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        return ResponseEntity.ok(enrollmentService.enrollStudent(student, course));
    }
}
