package com.example.trainingcenter.service;

import com.example.trainingcenter.entity.Course;
import com.example.trainingcenter.entity.Group;
import com.example.trainingcenter.repository.CourseRepository;
import com.example.trainingcenter.repository.GroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PedagogicService {

    private final CourseRepository courseRepository;
    private final GroupRepository groupRepository;
    private final com.example.trainingcenter.repository.SpecialtyRepository specialtyRepository;
    private final com.example.trainingcenter.repository.AcademicYearRepository academicYearRepository;
    private final com.example.trainingcenter.repository.ScheduleRepository scheduleRepository;

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course createCourse(Course course) {
        Course savedCourse = courseRepository.save(course);
        syncCourseWithGroups(savedCourse);
        return savedCourse;
    }

    public List<Course> getCoursesBySpecialty(com.example.trainingcenter.entity.Specialty specialty) {
        return courseRepository.findBySpecialtiesContaining(specialty);
    }

    public void syncCourseWithGroups(Course course) {
        // Find all groups whose specialty is in the course's specialties list
        if (course.getSpecialties() == null || course.getSpecialties().isEmpty()) {
            return;
        }

        List<Group> matchingGroups = groupRepository.findBySpecialtyIn(course.getSpecialties());
        for (Group group : matchingGroups) {
            if (!group.getCourses().contains(course)) {
                group.getCourses().add(course);
                groupRepository.save(group);
            }
        }

        // Remove course from groups that no longer match the specialties (if
        // applicable)
        List<Group> allGroups = groupRepository.findAll();
        for (Group group : allGroups) {
            if (group.getSpecialty() != null && !course.getSpecialties().contains(group.getSpecialty())) {
                if (group.getCourses().contains(course)) {
                    group.getCourses().remove(course);
                    groupRepository.save(group);
                }
            }
        }
    }

    public List<Group> getAllGroups() {
        return groupRepository.findAll();
    }

    public Group createGroup(Group group) {
        return groupRepository.save(group);
    }

    public Group createGroup(String name, Long specialtyId, Long academicYearId) {
        com.example.trainingcenter.entity.Specialty specialty = null;
        if (specialtyId != null) {
            specialty = specialtyRepository.findById(specialtyId).orElse(null);
        }

        com.example.trainingcenter.entity.AcademicYear year = null;
        if (academicYearId != null) {
            year = academicYearRepository.findById(academicYearId).orElse(null);
        }

        Group group = Group.builder()
                .name(name)
                .specialty(specialty)
                .academicYear(year)
                .build();
        return groupRepository.save(group);
    }

    public void assignCourseToGroup(Long groupId, Long courseId) {
        Group group = groupRepository.findById(groupId).orElseThrow();
        Course course = courseRepository.findById(courseId).orElseThrow();
        if (group.getCourses() == null) {
            group.setCourses(new java.util.ArrayList<>());
        }
        group.getCourses().add(course);
        groupRepository.save(group);
    }

    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id).orElse(null);
    }

    public void deleteGroup(Long id) {
        groupRepository.deleteById(id);
    }

    public Group getGroupById(Long id) {
        return groupRepository.findById(id).orElse(null);
    }

    public List<com.example.trainingcenter.entity.Schedule> getSchedulesByGroup(Long groupId) {
        return scheduleRepository.findByGroupId(groupId);
    }

    public void fixMissingCourseLinks() {
        // Fix Java Avancé & Algo -> Dev Spec
        var devSpec = specialtyRepository.findByName("Développement Logiciel");
        if (devSpec != null) {
            var courses = courseRepository.findByTitleIn(java.util.List.of("Java Avancé", "Algorithmique"));
            for (var c : courses) {
                if (c.getSpecialties() == null || c.getSpecialties().isEmpty()) {
                    c.setSpecialties(java.util.List.of(devSpec));
                    createCourse(c); // This triggers sync
                    System.out.println("Fixed missing link for course: " + c.getTitle());
                }
            }
        }

        // Fix Cisco -> Reseau Spec
        var reseauSpec = specialtyRepository.findByName("Réseaux et Télécoms");
        if (reseauSpec != null) {
            var courses = courseRepository.findByTitleIn(java.util.List.of("Cisco CCNA"));
            for (var c : courses) {
                if (c.getSpecialties() == null || c.getSpecialties().isEmpty()) {
                    c.setSpecialties(java.util.List.of(reseauSpec));
                    createCourse(c); // This triggers sync
                    System.out.println("Fixed missing link for course: " + c.getTitle());
                }
            }
        }

        // Fix React Js -> Dev Spec (Basma's course)
        if (devSpec != null) {
            var courseReact = courseRepository.findByTitleIn(java.util.List.of("React Js"));
            for (var c : courseReact) {
                if (c.getSpecialties() == null || c.getSpecialties().isEmpty()) {
                    c.setSpecialties(java.util.List.of(devSpec));
                    createCourse(c); // This triggers sync
                    System.out.println("Fixed missing link for course: " + c.getTitle());
                }
            }
        }
    }
}
