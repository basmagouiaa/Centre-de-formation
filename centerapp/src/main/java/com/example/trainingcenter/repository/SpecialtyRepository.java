package com.example.trainingcenter.repository;

import com.example.trainingcenter.entity.Specialty;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpecialtyRepository extends JpaRepository<Specialty, Long> {
    com.example.trainingcenter.entity.Specialty findByName(String name);
}
