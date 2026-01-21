package com.example.trainingcenter.repository;

import com.example.trainingcenter.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
        List<Schedule> findByGroupId(Long groupId);

        List<Schedule> findByDayOfWeek(DayOfWeek dayOfWeek);

        @Query("SELECT COUNT(s) > 0 FROM Schedule s WHERE s.classroom.id = :classroomId AND s.dayOfWeek = :dayOfWeek AND ((s.startTime < :endTime AND s.endTime > :startTime))")
        boolean existsByClassroomAndTime(@Param("classroomId") Long classroomId,
                        @Param("dayOfWeek") DayOfWeek dayOfWeek,
                        @Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime);

        @Query("SELECT COUNT(s) > 0 FROM Schedule s WHERE s.course.trainer.id = :trainerId AND s.dayOfWeek = :dayOfWeek AND ((s.startTime < :endTime AND s.endTime > :startTime))")
        boolean existsByTrainerAndTime(@Param("trainerId") Long trainerId, @Param("dayOfWeek") DayOfWeek dayOfWeek,
                        @Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime);
}
