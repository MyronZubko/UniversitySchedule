package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.RoleRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.StudentRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class StudentServiceTest {

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        roleRepository.deleteAll();

        Role studentRole = new Role();
        studentRole.setName("STUDENT");
        roleRepository.save(studentRole);
    }

    @Test
    void shouldCreateStudentSuccessfully() {
        Student student = new Student();
        student.setUserName("ivan.smith");
        student.setPassword("secret123");
        student.setFirstName("Ivan");
        student.setLastName("Smith");

        Student savedStudent = studentService.createStudent(student);

        assertNotNull(savedStudent.getId());
        assertEquals("ivan.smith", savedStudent.getUserName());
        assertTrue(passwordEncoder.matches("secret123", savedStudent.getPassword()));

        assertNotNull(savedStudent.getRoles());
        assertFalse(savedStudent.getRoles().isEmpty());
        assertTrue(savedStudent.getRoles().stream().anyMatch(r -> r.getName().equals("STUDENT")));
    }

    @Test
    void shouldFindStudentById() {
        Student student = new Student();
        student.setUserName("jane.doe");
        student.setPassword("testPass");
        student.setFirstName("Jane");
        student.setLastName("Doe");
        Student saved = studentService.createStudent(student);

        Student found = studentService.findById(saved.getId());

        assertEquals("Jane", found.getFirstName());
        assertEquals("Doe", found.getLastName());
    }

    @Test
    void shouldUpdateStudent() {
        Student student = new Student();
        student.setUserName("mark.jones");
        student.setPassword("pass");
        student.setFirstName("Mark");
        student.setLastName("Jones");
        Student saved = studentService.createStudent(student);

        saved.setFirstName("Marcus");
        saved.setLastName("Johnson");
        saved.setUserName("marcus.johnson");

        Student updated = studentService.updateStudent(saved.getId(), saved);

        assertEquals("Marcus", updated.getFirstName());
        assertEquals("Johnson", updated.getLastName());
        assertEquals("marcus.johnson", updated.getUserName());
    }

    @Test
    void shouldDeleteStudent() {
        Student student = new Student();
        student.setUserName("delete.me");
        student.setPassword("temp");
        student.setFirstName("Delete");
        student.setLastName("Me");

        Student saved = studentService.createStudent(student);

        studentService.deleteById(saved.getId());

        Optional<Student> result = studentRepository.findById(saved.getId());
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindAllStudentsPaged() {
        for (int i = 0; i < 5; i++) {
            Student student = new Student();
            student.setUserName("student" + i);
            student.setPassword("pass" + i);
            student.setFirstName("First" + i);
            student.setLastName("Last" + i);
            studentService.createStudent(student);
        }

        Page<Student> page = studentService.findAllStudent(PageRequest.of(0, 3));

        assertEquals(3, page.getContent().size());
    }

    @Test
    void shouldCheckExistenceByName() {
        Student student = new Student();
        student.setUserName("exist.user");
        student.setPassword("1234");
        student.setFirstName("Exist");
        student.setLastName("User");
        studentService.createStudent(student);

        boolean exists = studentService.existsByStudentName("Exist", "User");
        assertTrue(exists);
    }

    @Test
    void shouldCheckExistenceById() {
        Student student = new Student();
        student.setUserName("id.checker");
        student.setPassword("pass");
        student.setFirstName("ID");
        student.setLastName("Checker");
        Student saved = studentService.createStudent(student);

        boolean exists = studentService.existsByStudentId(saved.getId());
        assertTrue(exists);
    }
}
