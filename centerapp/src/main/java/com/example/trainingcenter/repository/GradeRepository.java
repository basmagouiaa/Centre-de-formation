package com.example.trainingcenter.repository;

import com.example.trainingcenter.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GradeRepository extends JpaRepository<Grade, Long> {
}
