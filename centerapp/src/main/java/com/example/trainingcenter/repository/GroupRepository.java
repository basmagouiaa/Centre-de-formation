package com.example.trainingcenter.repository;

import com.example.trainingcenter.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GroupRepository extends JpaRepository<Group, Long> {
    List<Group> findByAcademicYearId(Long academicYearId);

    List<Group> findBySpecialtyIn(java.util.Collection<com.example.trainingcenter.entity.Specialty> specialties);
}
