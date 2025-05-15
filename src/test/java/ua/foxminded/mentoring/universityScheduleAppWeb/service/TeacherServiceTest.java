package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.TeacherRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class TeacherServiceTest {

    @Autowired
    private TeacherService teacherService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TeacherRepository teacherRepository;
    @BeforeEach
    void setUp() {
        teacherRepository.deleteAll();
    }

    @Test
    void shouldCreateTeacherSuccessfully() {
        Teacher teacher = new Teacher();
        teacher.setUserName("ivan.petrenko");
        teacher.setPassword("mySecret123");
        teacher.setFirstName("Іван");
        teacher.setLastName("Петренко");

        Teacher savedTeacher = teacherService.createTeacher(teacher, passwordEncoder);

        assertNotNull(savedTeacher.getId());
        assertEquals("ivan.petrenko", savedTeacher.getUserName());
        assertEquals(Role.TEACHER, savedTeacher.getRole());
        assertTrue(passwordEncoder.matches("mySecret123", savedTeacher.getPassword()));
    }
}
