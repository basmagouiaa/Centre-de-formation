package com.example.trainingcenter.controller.ssr;

import com.example.trainingcenter.service.ReferentialService;
import com.example.trainingcenter.entity.Specialty;
import com.example.trainingcenter.entity.Classroom;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ReferentialController {

    private final ReferentialService referentialService;

    // Specialties
    @GetMapping("/specialties")
    public String specialties(Model model) {
        model.addAttribute("specialties", referentialService.getAllSpecialties());
        model.addAttribute("newSpecialty", new Specialty());
        return "admin/specialties";
    }

    @PostMapping("/specialties")
    public String addSpecialty(@ModelAttribute Specialty specialty) {
        referentialService.createSpecialty(specialty);
        return "redirect:/admin/specialties";
    }

    @GetMapping("/specialties/delete/{id}")
    public String deleteSpecialty(@PathVariable Long id) {
        referentialService.deleteSpecialty(id);
        return "redirect:/admin/specialties";
    }

    @GetMapping("/specialties/edit/{id}")
    public String editSpecialty(@PathVariable Long id, Model model) {
        model.addAttribute("specialties", referentialService.getAllSpecialties());
        model.addAttribute("newSpecialty", referentialService.getSpecialtyById(id));
        return "admin/specialties";
    }

    // Classrooms
    @GetMapping("/classrooms")
    public String classrooms(Model model) {
        model.addAttribute("classrooms", referentialService.getAllClassrooms());
        model.addAttribute("newClassroom", new Classroom());
        return "admin/classrooms";
    }

    @PostMapping("/classrooms")
    public String addClassroom(@ModelAttribute Classroom classroom) {
        referentialService.createClassroom(classroom);
        return "redirect:/admin/classrooms";
    }

    @GetMapping("/classrooms/delete/{id}")
    public String deleteClassroom(@PathVariable Long id) {
        referentialService.deleteClassroom(id);
        return "redirect:/admin/classrooms";
    }

    @GetMapping("/classrooms/edit/{id}")
    public String editClassroom(@PathVariable Long id, Model model) {
        model.addAttribute("classrooms", referentialService.getAllClassrooms());
        model.addAttribute("newClassroom", referentialService.getClassroomById(id));
        return "admin/classrooms";
    }
}
