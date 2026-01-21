package com.example.trainingcenter.service;

import com.example.trainingcenter.entity.Schedule;
import com.example.trainingcenter.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PlanningService {

    private final ScheduleRepository scheduleRepository;
    private final com.example.trainingcenter.repository.GroupRepository groupRepository;

    public List<com.example.trainingcenter.entity.Group> getAllGroups() {
        return groupRepository.findAll();
    }

    public List<Schedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    public Schedule createSchedule(Schedule schedule) {
        // Check Room Conflict
        if (scheduleRepository.existsByClassroomAndTime(
                schedule.getClassroom().getId(),
                schedule.getDayOfWeek(),
                schedule.getStartTime(),
                schedule.getEndTime())) {
            throw new IllegalStateException("Classroom is occupied at this time.");
        }

        // Check Trainer Conflict
        if (scheduleRepository.existsByTrainerAndTime(
                schedule.getCourse().getTrainer().getId(),
                schedule.getDayOfWeek(),
                schedule.getStartTime(),
                schedule.getEndTime())) {
            throw new IllegalStateException("Trainer is busy at this time.");
        }

        return scheduleRepository.save(schedule);
    }
}
