package com.example.trainingcenter.controller.ssr;

import com.example.trainingcenter.service.UserManagementService;
import com.example.trainingcenter.service.PedagogicService;
import com.example.trainingcenter.service.ReferentialService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class UserManagementController {

    private final UserManagementService userManagementService;
    private final PedagogicService pedagogicService;
    private final ReferentialService referentialService;

    // Students
    @GetMapping("/students")
    public String students(Model model) {
        try {
            java.util.List<com.example.trainingcenter.entity.Student> students = userManagementService.getAllStudents();
            java.util.List<com.example.trainingcenter.entity.Group> groups = pedagogicService.getAllGroups();
            System.out.println("DEBUG: Loading students list, size=" + (students != null ? students.size() : "null"));
            model.addAttribute("students", students);
            model.addAttribute("groups", groups);
            model.addAttribute("editStudent", null); // Explicitly set to null
            return "admin/students";
        } catch (Exception e) {
            System.err.println("CRITICAL ERROR in UserManagementController.students: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/students")
    public String addStudent(@RequestParam(required = false) Long id,
            @RequestParam String email,
            @RequestParam(required = false) String password,
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam Long groupId) {
        if (id != null) {
            userManagementService.updateStudent(id, email, firstName, lastName, groupId);
        } else {
            userManagementService.createStudent(email, password, firstName, lastName, groupId);
        }
        return "redirect:/admin/students";
    }

    @GetMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable Long id) {
        userManagementService.deleteStudent(id);
        return "redirect:/admin/students";
    }

    @GetMapping("/students/edit/{id}")
    public String editStudent(@PathVariable Long id, Model model) {
        model.addAttribute("students", userManagementService.getAllStudents());
        model.addAttribute("groups", pedagogicService.getAllGroups());
        model.addAttribute("editStudent", userManagementService.getStudentById(id));
        return "admin/students";
    }

    // Trainers
    @GetMapping("/trainers")
    public String trainers(Model model) {
        try {
            java.util.List<com.example.trainingcenter.entity.Trainer> trainers = userManagementService.getAllTrainers();
            java.util.List<com.example.trainingcenter.entity.Specialty> specialties = referentialService
                    .getAllSpecialties();
            System.out.println("DEBUG: Loading trainers list, size=" + (trainers != null ? trainers.size() : "null"));
            model.addAttribute("trainers", trainers);
            model.addAttribute("specialties", specialties);
            model.addAttribute("editTrainer", null);
            return "admin/trainers";
        } catch (Exception e) {
            System.err.println("CRITICAL ERROR in UserManagementController.trainers: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/trainers")
    public String addTrainer(@RequestParam(required = false) Long id,
            @RequestParam String email,
            @RequestParam(required = false) String password,
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam Long specialtyId) {
        if (id != null) {
            userManagementService.updateTrainer(id, email, firstName, lastName, specialtyId);
        } else {
            userManagementService.createTrainer(email, password, firstName, lastName, specialtyId);
        }
        return "redirect:/admin/trainers";
    }

    @GetMapping("/trainers/delete/{id}")
    public String deleteTrainer(@PathVariable Long id) {
        userManagementService.deleteTrainer(id);
        return "redirect:/admin/trainers";
    }

    @GetMapping("/trainers/edit/{id}")
    public String editTrainer(@PathVariable Long id, Model model) {
        model.addAttribute("trainers", userManagementService.getAllTrainers());
        model.addAttribute("specialties", referentialService.getAllSpecialties());
        model.addAttribute("editTrainer", userManagementService.getTrainerById(id));
        return "admin/trainers";
    }
}
