package com.example.trainingcenter.service;

import com.example.trainingcenter.entity.Role;
import com.example.trainingcenter.entity.AppUser;
import com.example.trainingcenter.entity.Student;
import com.example.trainingcenter.entity.Trainer;
import com.example.trainingcenter.repository.AppUserRepository;
import com.example.trainingcenter.repository.StudentRepository;
import com.example.trainingcenter.repository.TrainerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserManagementService {

    private final AppUserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TrainerRepository trainerRepository;
    private final com.example.trainingcenter.repository.GroupRepository groupRepository;
    private final com.example.trainingcenter.repository.SpecialtyRepository specialtyRepository;
    private final PasswordEncoder passwordEncoder;

    public Student createStudent(String email, String password, String firstName, String lastName, Long groupId) {
        AppUser user = AppUser.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .firstName(firstName)
                .lastName(lastName)
                .role(Role.STUDENT)
                .build();
        userRepository.save(user);

        com.example.trainingcenter.entity.Group group = groupRepository.findById(groupId).orElseThrow();
        String matricule = generateMatricule();

        Student student = Student.builder()
                .user(user)
                .group(group)
                .matricule(matricule)
                .build();
        return studentRepository.save(student);
    }

    private String generateMatricule() {
        return studentRepository.findTopByOrderByMatriculeDesc()
                .map(s -> {
                    String lastMatricule = s.getMatricule();
                    // Assuming format STU-XXXX
                    if (lastMatricule != null && lastMatricule.startsWith("STU-")) {
                        try {
                            int lastNum = Integer.parseInt(lastMatricule.substring(4));
                            return String.format("STU-%04d", lastNum + 1);
                        } catch (NumberFormatException e) {
                            return "STU-0001";
                        }
                    }
                    return "STU-0001";
                })
                .orElse("STU-0001");
    }

    public Trainer createTrainer(String email, String password, String firstName, String lastName, Long specialtyId) {
        AppUser user = AppUser.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .firstName(firstName)
                .lastName(lastName)
                .role(Role.TRAINER)
                .build();
        userRepository.save(user);

        com.example.trainingcenter.entity.Specialty specialty = specialtyRepository.findById(specialtyId).orElseThrow();

        Trainer trainer = Trainer.builder()
                .user(user)
                .specialty(specialty)
                .build();
        return trainerRepository.save(trainer);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public List<Trainer> getAllTrainers() {
        return trainerRepository.findAll();
    }

    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id).orElseThrow();
        AppUser user = student.getUser();
        studentRepository.delete(student);
        userRepository.delete(user);
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id).orElse(null);
    }

    public Student updateStudent(Long id, String email, String firstName, String lastName, Long groupId) {
        Student student = studentRepository.findById(id).orElseThrow();
        AppUser user = student.getUser();
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        userRepository.save(user);

        com.example.trainingcenter.entity.Group group = groupRepository.findById(groupId).orElseThrow();
        student.setGroup(group);
        return studentRepository.save(student);
    }

    public void deleteTrainer(Long id) {
        Trainer trainer = trainerRepository.findById(id).orElseThrow();
        AppUser user = trainer.getUser();
        trainerRepository.delete(trainer);
        userRepository.delete(user);
    }

    public Trainer getTrainerById(Long id) {
        return trainerRepository.findById(id).orElse(null);
    }

    public Trainer updateTrainer(Long id, String email, String firstName, String lastName, Long specialtyId) {
        Trainer trainer = trainerRepository.findById(id).orElseThrow();
        AppUser user = trainer.getUser();
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        userRepository.save(user);

        com.example.trainingcenter.entity.Specialty specialty = specialtyRepository.findById(specialtyId).orElseThrow();
        trainer.setSpecialty(specialty);
        return trainerRepository.save(trainer);
    }
}
