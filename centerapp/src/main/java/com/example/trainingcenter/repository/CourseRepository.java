package com.example.trainingcenter.repository;

import com.example.trainingcenter.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByTrainerId(Long trainerId);

    List<Course> findBySpecialtiesContaining(com.example.trainingcenter.entity.Specialty specialty);

    List<Course> findByTitleIn(java.util.List<String> titles);

    List<Course> findTop5ByOrderByIdDesc();
}
