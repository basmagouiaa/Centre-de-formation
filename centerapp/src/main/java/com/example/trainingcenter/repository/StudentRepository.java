package com.example.trainingcenter.repository;

import com.example.trainingcenter.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findTopByOrderByMatriculeDesc();

    Optional<Student> findByUserEmail(String email);

    java.util.List<Student> findTop5ByOrderByIdDesc();
}
