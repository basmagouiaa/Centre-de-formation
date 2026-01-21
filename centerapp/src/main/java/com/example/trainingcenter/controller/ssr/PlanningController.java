package com.example.trainingcenter.controller.ssr;

import com.example.trainingcenter.service.PlanningService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class PlanningController {

    private final PlanningService planningService;

    @GetMapping("/planning")
    public String planning(Model model) {
        var groups = planningService.getAllGroups();
        var schedules = planningService.getAllSchedules();

        // Group schedules by group ID for the grid
        var groupScheduleMap = new java.util.HashMap<Long, java.util.Map<String, com.example.trainingcenter.entity.Schedule>>();

        for (var group : groups) {
            groupScheduleMap.put(group.getId(), new java.util.HashMap<>());
        }

        for (var schedule : schedules) {
            if (schedule.getGroup() != null) {
                String key = schedule.getDayOfWeek() + "_" + schedule.getStartTime().toString().substring(0, 5);
                groupScheduleMap.get(schedule.getGroup().getId()).put(key, schedule);
            }
        }

        model.addAttribute("groups", groups);
        model.addAttribute("groupScheduleMap", groupScheduleMap);
        model.addAttribute("schedules", schedules);
        return "admin/planning";
    }
}
