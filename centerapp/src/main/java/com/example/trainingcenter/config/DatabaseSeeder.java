package com.example.trainingcenter.config;

import com.example.trainingcenter.entity.Role;
import com.example.trainingcenter.entity.AppUser;
import com.example.trainingcenter.repository.*;
import com.example.trainingcenter.service.PedagogicService;
import com.example.trainingcenter.service.ReferentialService;
import com.example.trainingcenter.service.UserManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DatabaseSeeder {

        private final EnrollmentRepository enrollmentRepository;
        private final GradeRepository gradeRepository;
        private final ScheduleRepository scheduleRepository;
        private final SemesterRepository semesterRepository;
        private final SessionRepository sessionRepository;
        private final CourseMaterialRepository courseMaterialRepository;
        private final CourseRepository courseRepository;
        private final StudentRepository studentRepository;
        private final TrainerRepository trainerRepository;
        private final GroupRepository groupRepository;
        private final ClassroomRepository classroomRepository;
        private final SpecialtyRepository specialtyRepository;
        private final AcademicYearRepository academicYearRepository;
        private final AppUserRepository appUserRepository;

        private final UserManagementService userManagementService;
        private final PedagogicService pedagogicService;
        private final ReferentialService referentialService;
        private final PasswordEncoder passwordEncoder;
        private final jakarta.persistence.EntityManager entityManager;
        private final org.springframework.transaction.PlatformTransactionManager transactionManager;

        @Bean
        public CommandLineRunner seedDatabase() {
                return args -> {
                        new org.springframework.transaction.support.TransactionTemplate(transactionManager)
                                        .execute(status -> {
                                                if (appUserRepository.count() == 0) {
                                                        System.out.println(
                                                                        "Database is empty. Seeding initial data...");
                                                        cleanDatabase();
                                                        seedTestData();
                                                } else {
                                                        System.out.println(
                                                                        "Database already contains data. Skipping seeding.");
                                                }
                                                return null;
                                        });
                };
        }

        public void cleanDatabase() {
                System.out.println("Cleaning database...");

                // Use deleteAllInBatch or native queries to bypass JPA cache/loading issues
                enrollmentRepository.deleteAllInBatch();
                gradeRepository.deleteAllInBatch();
                scheduleRepository.deleteAllInBatch();
                courseMaterialRepository.deleteAllInBatch();

                // Clear Join Tables First
                entityManager.createNativeQuery("DELETE FROM group_courses").executeUpdate();
                entityManager.createNativeQuery("DELETE FROM course_specialties").executeUpdate();

                courseRepository.deleteAllInBatch();
                studentRepository.deleteAllInBatch();
                trainerRepository.deleteAllInBatch();
                groupRepository.deleteAllInBatch(); // Group depends on Specialty and Year

                // Deleting Sessions (Semesters are Sessions)
                semesterRepository.deleteAllInBatch();
                sessionRepository.deleteAllInBatch();

                academicYearRepository.deleteAllInBatch();
                classroomRepository.deleteAllInBatch();

                // Specialties might be referenced by Trainer/Group, deleted above.
                specialtyRepository.deleteAllInBatch();

                // Finally users
                appUserRepository.deleteAllInBatch();

                entityManager.flush();
                entityManager.clear(); // Clear persistence context

                System.out.println("Database cleaned.");
        }

        public void seedTestData() {
                System.out.println("Seeding test data...");

                // 1. Admin
                var admin = AppUser.builder()
                                .firstName("Admin")
                                .lastName("System")
                                .email("admin@test.com")
                                .password(passwordEncoder.encode("password"))
                                .role(Role.ADMIN)
                                .build();
                appUserRepository.save(admin);
                System.out.println("Admin created: admin@test.com / password");

                // 2. Reference Data
                // Academic Year
                var year = com.example.trainingcenter.entity.AcademicYear.builder()
                                .name("2025-2026")
                                .startDate(LocalDate.of(2025, 9, 1))
                                .endDate(LocalDate.of(2026, 6, 30))
                                .build();
                year = referentialService.createAcademicYear(year);

                // Specialty
                var specialty = com.example.trainingcenter.entity.Specialty.builder()
                                .name("Développement Web")
                                .description("Formation Fullstack")
                                .build();
                specialty = referentialService.createSpecialty(specialty);

                // Classroom
                var classroom = com.example.trainingcenter.entity.Classroom.builder()
                                .name("Salle Labo 1")
                                .capacity(20)
                                .build();
                referentialService.createClassroom(classroom);

                // 3. Trainer (1 Trainer)
                // Using Service ensures AppUser + Trainer entities are linked
                var trainer = userManagementService.createTrainer(
                                "trainer@test.com",
                                "password",
                                "Sami",
                                "Trainer",
                                specialty.getId());
                System.out.println("Trainer created: trainer@test.com / password");

                // 4. Course
                var course = com.example.trainingcenter.entity.Course.builder()
                                .title("Spring Boot & React")
                                .credits(10)
                                .trainer(trainer)
                                .specialties(List.of(specialty))
                                .build();
                pedagogicService.createCourse(course);

                // 5. Group
                var group = pedagogicService.createGroup("Groupe Dev-1", specialty.getId(), year.getId());

                // 6. Student (1 Student)
                var student = userManagementService.createStudent(
                                "student@test.com",
                                "password",
                                "Ali",
                                "Student",
                                group.getId());
                System.out.println("Student created: student@test.com / password");

                // 7. Enrollment (Student -> Group) - Likely handled by createStudent or needs
                // explicit enrollment
                // Checking createStudent implementation/Student entity, it links group but
                // Enrollment entity might be separate/redundant
                // or Enrollment is the many-to-many link.
                // Let's create an explicit enrollment record to be safe/complete if Enrollment
                // entity is used for tracking.
                // But Student entity has `group_id` directly, so it might be enough.
                // If Enrollment exists as a separate entity, let's create it.
                // "je veut ... student ... des planification dans cour" -> implies we might
                // need planning too.

                // Planning (Schedule)
                // Schedule links Course, Group, Classroom.
                // Let's create one Schedule entry.

                var schedule = com.example.trainingcenter.entity.Schedule.builder()
                                .course(course)
                                .classroom(classroom)
                                .group(group)
                                .dayOfWeek(java.time.DayOfWeek.MONDAY)
                                .startTime(java.time.LocalTime.of(9, 0))
                                .endTime(java.time.LocalTime.of(12, 0))
                                .build();
                scheduleRepository.save(schedule);
                System.out.println("Schedule created for Monday 9-12.");

                // 8. Explicit Link Course -> Group
                // This ensures the student (via group) can see the course
                pedagogicService.assignCourseToGroup(group.getId(), course.getId());
                System.out.println("Course assigned to Group.");

                // 9. Enrollment & Grade (Evaluation)
                // "Inscrit" status
                var grade = com.example.trainingcenter.entity.Grade.builder()
                                .gradeValue(15.5)
                                .remark("Excellent work")
                                .build();

                var enrollment = com.example.trainingcenter.entity.Enrollment.builder()
                                .student(student)
                                .course(course)
                                .status(com.example.trainingcenter.entity.EnrollmentStatus.APPROVED)
                                .grade(grade)
                                .build();

                enrollmentRepository.save(enrollment);
                System.out.println("Student enrolled with grade 15.5");

                System.out.println("Test data seeding completed.");
        }
}
