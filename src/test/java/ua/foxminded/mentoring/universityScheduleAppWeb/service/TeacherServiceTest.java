package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.RoleRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.TeacherRepository;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class TeacherServiceTest {

    @Autowired
    private TeacherService teacherService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @BeforeEach
    void setUp() {
        teacherRepository.deleteAll();
        roleRepository.deleteAll();

        Role teacherRole = new Role();
        teacherRole.setName("TEACHER");
        roleRepository.save(teacherRole);
    }

    @Test
    void shouldCreateTeacherSuccessfully() {
        Teacher teacher = new Teacher();
        teacher.setUserName("ivan.petrenko");
        teacher.setPassword("mySecret123");
        teacher.setFirstName("Ivan");
        teacher.setLastName("Petrenko");

        Teacher savedTeacher = teacherService.createTeacher(teacher);

        assertNotNull(savedTeacher.getId());
        assertEquals("ivan.petrenko", savedTeacher.getUserName());
        assertTrue(passwordEncoder.matches("mySecret123", savedTeacher.getPassword()));
        assertNotNull(savedTeacher.getRoles());
        assertFalse(savedTeacher.getRoles().isEmpty());
        assertTrue(savedTeacher.getRoles().stream().anyMatch(role -> "TEACHER".equals(role.getName())));
    }

    @Test
    void shouldFindTeacherById() {
        Teacher teacher = new Teacher();
        teacher.setUserName("ivan.sydorenko");
        teacher.setPassword("pass123");
        teacher.setFirstName("Ivan");
        teacher.setLastName("Sydorenko");

        Teacher savedTeacher = teacherService.createTeacher(teacher);
        Teacher found = teacherService.findById(savedTeacher.getId());

        assertEquals(savedTeacher.getUserName(), found.getUserName());
    }

    @Test
    void shouldThrowWhenTeacherNotFoundById() {
        assertThrows(EntityNotFoundException.class, () -> teacherService.findById(999L));
    }

    @Test
    void shouldDeleteTeacher() {
        Teacher teacher = new Teacher();
        teacher.setUserName("ivan.koval");
        teacher.setPassword("pass1234");
        teacher.setFirstName("Ivan");
        teacher.setLastName("Koval");

        Teacher savedTeacher = teacherService.createTeacher(teacher);
        teacherService.deleteById(savedTeacher.getId());

        assertFalse(teacherRepository.existsById(savedTeacher.getId()));
    }

    @Test
    void shouldUpdateTeacher() {
        Teacher teacher = new Teacher();
        teacher.setUserName("ivan.bondarenko");
        teacher.setPassword("123456");
        teacher.setFirstName("Ivan");
        teacher.setLastName("Bondarenko");

        Teacher saved = teacherService.createTeacher(teacher);

        Teacher update = new Teacher();
        update.setUserName("ivan.b");
        update.setFirstName("IvanUpdated");
        update.setLastName("BondUpdated");

        Teacher updated = teacherService.updateTeacher(saved.getId(), update);

        assertEquals("IvanUpdated", updated.getFirstName());
        assertEquals("BondUpdated", updated.getLastName());
        assertEquals("ivan.b", updated.getUserName());
    }

    @Test
    void shouldFindByFirstNameAndLastName() {
        Teacher teacher = new Teacher();
        teacher.setUserName("ivan.melnichenko");
        teacher.setPassword("secretpass");
        teacher.setFirstName("Ivan");
        teacher.setLastName("Melnichenko");

        teacherService.createTeacher(teacher);

        Teacher found = teacherService.findByFirstNameAndLastName("Ivan", "Melnichenko");

        assertEquals("ivan.melnichenko", found.getUserName());
    }

    @Test
    void shouldReturnTrueIfTeacherExistsByName() {
        Teacher teacher = new Teacher();
        teacher.setUserName("ivan.lutsenko");
        teacher.setPassword("mypwd");
        teacher.setFirstName("Ivan");
        teacher.setLastName("Lutsenko");

        teacherService.createTeacher(teacher);

        assertTrue(teacherService.existsByTeacherName("Ivan", "Lutsenko"));
    }

    @Test
    void shouldReturnFalseIfTeacherDoesNotExistById() {
        assertFalse(teacherService.existsByTeacherId(123L));
    }
}

