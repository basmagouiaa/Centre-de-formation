package com.example.trainingcenter.controller.csr;

import com.example.trainingcenter.entity.AppUser;
import com.example.trainingcenter.entity.Course;
import com.example.trainingcenter.entity.Enrollment;
import com.example.trainingcenter.entity.Role;
import com.example.trainingcenter.entity.Student;
import com.example.trainingcenter.entity.Trainer;
import com.example.trainingcenter.repository.CourseRepository;
import com.example.trainingcenter.repository.EnrollmentRepository;
import com.example.trainingcenter.repository.TrainerRepository;
import com.example.trainingcenter.security.JwtService;
import com.example.trainingcenter.service.NotificationService;
import com.example.trainingcenter.service.StatsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TrainerController.class)
@AutoConfigureMockMvc(addFilters = false) // Disable security filters for simplicity if needed, or keep them and use
                                          // WithMockUser
@org.springframework.test.context.TestPropertySource(properties = "application.security.jwt.cookie-name=AUTH_TOKEN")
public class TrainerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TrainerRepository trainerRepository;

    @MockBean
    private CourseRepository courseRepository;

    @MockBean
    private EnrollmentRepository enrollmentRepository;

    @MockBean
    private StatsService statsService;

    @MockBean
    private NotificationService notificationService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    private Trainer trainer;
    private Course course;
    private Enrollment enrollment;
    private Student student;

    @BeforeEach
    void setUp() {
        AppUser user = new AppUser();
        user.setEmail("trainer@test.com");
        user.setRole(Role.TRAINER);

        trainer = new Trainer();
        trainer.setId(1L);
        trainer.setUser(user);

        AppUser studentUser = new AppUser();
        studentUser.setEmail("student@test.com");
        studentUser.setRole(Role.STUDENT);

        student = new Student();
        student.setUser(studentUser);

        course = new Course();
        course.setId(10L);
        course.setTitle("Java Basics");
        course.setTrainer(trainer);

        enrollment = new Enrollment();
        enrollment.setId(100L);
        enrollment.setCourse(course);
        enrollment.setStudent(student);
    }

    @Test
    @WithMockUser(username = "trainer@test.com")
    void testSubmitGradeSuccessWithNullRole() throws Exception {
        // Explicitly set role to null to verify the fix in AppUser
        trainer.getUser().setRole(null);
        student.getUser().setRole(null);

        Mockito.when(trainerRepository.findByUserEmail("trainer@test.com")).thenReturn(Optional.of(trainer));
        Mockito.when(enrollmentRepository.findById(100L)).thenReturn(Optional.of(enrollment));
        Mockito.when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(i -> i.getArguments()[0]);

        TrainerController.GradeRequest request = new TrainerController.GradeRequest(15.0, "Good job");

        mockMvc.perform(post("/api/trainer/enrollments/100/grade")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "trainer@test.com")
    void testSubmitGradeNullValue() throws Exception {
        TrainerController.GradeRequest request = new TrainerController.GradeRequest(null, "Good job");

        mockMvc.perform(post("/api/trainer/enrollments/100/grade")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }
}
