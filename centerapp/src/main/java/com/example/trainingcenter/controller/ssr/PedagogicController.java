package com.example.trainingcenter.controller.ssr;

import com.example.trainingcenter.service.PedagogicService;
import com.example.trainingcenter.service.ReferentialService;
import com.example.trainingcenter.entity.Course;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class PedagogicController {

    private final PedagogicService pedagogicService;
    private final ReferentialService referentialService;
    private final com.example.trainingcenter.service.UserManagementService userManagementService;
    private final com.example.trainingcenter.service.PlanningService planningService;

    // Courses
    @GetMapping("/courses")
    public String courses(Model model) {
        model.addAttribute("courses", pedagogicService.getAllCourses());
        model.addAttribute("specialties", referentialService.getAllSpecialties());
        model.addAttribute("trainers", userManagementService.getAllTrainers());
        model.addAttribute("newCourse", new Course());
        return "admin/courses";
    }

    @PostMapping("/courses")
    public String addCourse(@ModelAttribute Course course,
            @RequestParam(required = false) List<Long> specialties,
            @RequestParam(required = false) Long trainerId) {

        if (specialties != null && !specialties.isEmpty()) {
            course.setSpecialties(referentialService.getAllSpecialties().stream()
                    .filter(s -> specialties.contains(s.getId()))
                    .collect(Collectors.toList()));
        }

        if (trainerId != null) {
            course.setTrainer(userManagementService.getTrainerById(trainerId));
        }

        pedagogicService.createCourse(course);
        return "redirect:/admin/courses";
    }

    @GetMapping("/courses/delete/{id}")
    public String deleteCourse(@PathVariable Long id) {
        pedagogicService.deleteCourse(id);
        return "redirect:/admin/courses";
    }

    @GetMapping("/courses/edit/{id}")
    public String editCourse(@PathVariable Long id, Model model) {
        model.addAttribute("courses", pedagogicService.getAllCourses());
        model.addAttribute("specialties", referentialService.getAllSpecialties());
        model.addAttribute("trainers", userManagementService.getAllTrainers());
        model.addAttribute("newCourse", pedagogicService.getCourseById(id));
        return "admin/courses";
    }

    // Groups
    @GetMapping("/groups")
    public String groups(Model model) {
        model.addAttribute("groups", pedagogicService.getAllGroups());
        model.addAttribute("specialties", referentialService.getAllSpecialties());
        model.addAttribute("years", referentialService.getAllAcademicYears());
        model.addAttribute("newGroup", new com.example.trainingcenter.entity.Group());
        return "admin/groups";
    }

    @PostMapping("/groups")
    public String addGroup(@ModelAttribute com.example.trainingcenter.entity.Group group,
            @RequestParam(required = false) Long specialtyId,
            @RequestParam(required = false) Long academicYearId) {

        if (group.getSpecialty() != null && group.getSpecialty().getId() != null) {
            specialtyId = group.getSpecialty().getId();
        }
        if (group.getAcademicYear() != null && group.getAcademicYear().getId() != null) {
            academicYearId = group.getAcademicYear().getId();
        }

        pedagogicService.createGroup(group.getName(), specialtyId, academicYearId);
        return "redirect:/admin/groups";
    }

    @GetMapping("/groups/delete/{id}")
    public String deleteGroup(@PathVariable Long id) {
        pedagogicService.deleteGroup(id);
        return "redirect:/admin/groups";
    }

    // Group Planning
    @GetMapping("/groups/{id}/planning")
    public String groupPlanning(@PathVariable Long id, Model model) {
        var group = pedagogicService.getGroupById(id);
        var schedules = pedagogicService.getSchedulesByGroup(id);

        // Create a map for easy access in the template
        // Create a map for easy access in the template
        var scheduleMap = new java.util.HashMap<String, com.example.trainingcenter.entity.Schedule>();
        var formatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm");

        System.out.println("Processing schedules for Group ID: " + id + ". Count: " + schedules.size());
        for (var schedule : schedules) {
            String key = schedule.getDayOfWeek().name() + "_" + schedule.getStartTime().format(formatter);
            scheduleMap.put(key, schedule);
            System.out.println("Mapped Key: '" + key + "' for Course: " + schedule.getCourse().getTitle());
        }

        model.addAttribute("group", group);
        model.addAttribute("schedules", schedules);
        model.addAttribute("scheduleMap", scheduleMap);

        // Form Data
        model.addAttribute("classrooms", referentialService.getAllClassrooms());
        model.addAttribute("courses", pedagogicService.getCoursesBySpecialty(group.getSpecialty()));
        model.addAttribute("newSchedule", new com.example.trainingcenter.entity.Schedule());

        return "admin/group-planning";
    }

    @PostMapping("/groups/{id}/planning")
    public String addSchedule(@PathVariable Long id,
            @ModelAttribute com.example.trainingcenter.entity.Schedule schedule,
            @RequestParam Long courseId,
            @RequestParam Long classroomId) {

        var group = pedagogicService.getGroupById(id);

        // Fetch full entities functionality required for validation
        var fullCourse = pedagogicService.getAllCourses().stream().filter(c -> c.getId().equals(courseId)).findFirst()
                .orElseThrow();
        var fullClassroom = referentialService.getAllClassrooms().stream().filter(c -> c.getId().equals(classroomId))
                .findFirst().orElseThrow();

        schedule.setGroup(group);
        schedule.setCourse(fullCourse);
        schedule.setClassroom(fullClassroom);

        try {
            planningService.createSchedule(schedule);
        } catch (IllegalStateException e) {
            return "redirect:/admin/groups/" + id + "/planning?error="
                    + java.net.URLEncoder.encode(e.getMessage(), java.nio.charset.StandardCharsets.UTF_8);
        }

        return "redirect:/admin/groups/" + id + "/planning";
    }
}
