package com.example.trainingcenter.service;

import com.example.trainingcenter.entity.AcademicYear;
import com.example.trainingcenter.entity.Classroom;
import com.example.trainingcenter.entity.Semester;
import com.example.trainingcenter.entity.Specialty;
import com.example.trainingcenter.repository.AcademicYearRepository;
import com.example.trainingcenter.repository.ClassroomRepository;
import com.example.trainingcenter.repository.SemesterRepository;
import com.example.trainingcenter.repository.SpecialtyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReferentialService {

    private final SpecialtyRepository specialtyRepository;
    private final ClassroomRepository classroomRepository;
    private final AcademicYearRepository academicYearRepository;
    private final SemesterRepository semesterRepository;

    // Specialty
    public List<Specialty> getAllSpecialties() {
        return specialtyRepository.findAll();
    }

    public Specialty createSpecialty(Specialty specialty) {
        return specialtyRepository.save(specialty);
    }

    public void deleteSpecialty(Long id) {
        specialtyRepository.deleteById(id);
    }

    public Specialty getSpecialtyById(Long id) {
        return specialtyRepository.findById(id).orElse(null);
    }

    // Classroom
    public List<Classroom> getAllClassrooms() {
        return classroomRepository.findAll();
    }

    public Classroom createClassroom(Classroom classroom) {
        return classroomRepository.save(classroom);
    }

    public void deleteClassroom(Long id) {
        classroomRepository.deleteById(id);
    }

    public Classroom getClassroomById(Long id) {
        return classroomRepository.findById(id).orElse(null);
    }

    // Academic Year
    public List<AcademicYear> getAllAcademicYears() {
        return academicYearRepository.findAll();
    }

    public AcademicYear createAcademicYear(AcademicYear year) {
        return academicYearRepository.save(year);
    }

    // Semester
    public List<Semester> getSemestersByYear(Long yearId) {
        return semesterRepository.findByAcademicYearId(yearId);
    }

    public Semester createSemester(Semester semester) {
        return semesterRepository.save(semester);
    }
}
