package com.example.trainingcenter.service;

import com.example.trainingcenter.entity.Course;
import com.example.trainingcenter.entity.Schedule;
import com.example.trainingcenter.entity.Student;
import com.example.trainingcenter.repository.*;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final StudentRepository studentRepository;
    private final TrainerRepository trainerRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final GroupRepository groupRepository;
    private final ClassroomRepository classroomRepository;
    private final SpecialtyRepository specialtyRepository;
    private final ScheduleRepository scheduleRepository;

    public Map<String, Long> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("studentsCount", studentRepository.count());
        stats.put("trainersCount", trainerRepository.count());
        stats.put("coursesCount", courseRepository.count());
        stats.put("enrollmentsCount", enrollmentRepository.count());
        stats.put("groupsCount", groupRepository.count());
        stats.put("classroomsCount", classroomRepository.count());
        stats.put("specialtiesCount", specialtyRepository.count());
        return stats;
    }

    public List<DashboardActivity> getRecentActivities() {
        List<DashboardActivity> activities = new ArrayList<>();

        // Recent Students
        List<Student> recentStudents = studentRepository.findTop5ByOrderByIdDesc();
        for (Student s : recentStudents) {
            String name = (s.getUser() != null) ? (s.getUser().getFirstName() + " " + s.getUser().getLastName())
                    : "Étudiant";
            activities.add(DashboardActivity.builder()
                    .title("Nouvel étudiant inscrit")
                    .description(name + " a rejoint le groupe "
                            + (s.getGroup() != null ? s.getGroup().getName() : "un groupe"))
                    .time("Récemment")
                    .icon("fas fa-user-plus")
                    .iconColor("var(--primary-color)")
                    .iconBg("rgba(99, 102, 241, 0.1)")
                    .build());
        }

        // Recent Courses
        List<Course> recentCourses = courseRepository.findTop5ByOrderByIdDesc();
        for (Course c : recentCourses) {
            activities.add(DashboardActivity.builder()
                    .title("Cours créé")
                    .description(c.getTitle() + " ajouté au catalogue")
                    .time("Récemment")
                    .icon("fas fa-book")
                    .iconColor("var(--secondary-color)")
                    .iconBg("rgba(139, 92, 246, 0.1)")
                    .build());
        }

        // Interleave or just return combined (Showing max 6 items typically fits UI)
        return activities.stream().limit(6).collect(Collectors.toList());
    }

    public List<Schedule> getTodaySchedule() {
        return scheduleRepository.findByDayOfWeek(LocalDate.now().getDayOfWeek());
    }

    @Data
    @Builder
    public static class DashboardActivity {
        private String title;
        private String description;
        private String time;
        private String icon;
        private String iconColor;
        private String iconBg;
    }
}
