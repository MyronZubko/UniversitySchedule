package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.CourseRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.StudentRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.TeacherRepository;



import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class CourseServiceTest {

    @Autowired
    private CourseService courseService;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    private Student student;
    private Teacher teacher;

    @BeforeEach
    void setUp() {
        courseRepository.deleteAll();
        studentRepository.deleteAll();
        teacherRepository.deleteAll();

        student = new Student();
        student.setFirstName("John");
        student.setLastName("Doe");
        student.setUserName("john.doe");
        student.setPassword("secret123");
        studentRepository.save(student);

        teacher = new Teacher();
        teacher.setFirstName("Jane");
        teacher.setLastName("Smith");
        teacher.setUserName("jane.smith");
        teacher.setPassword("secret456");
        teacherRepository.save(teacher);
    }


    @Test
    void shouldFindAllPaged() {
        for (int i = 1; i <= 7; i++) {
            Course c = new Course();
            c.setCourseName("Course " + i);
            c.setCourseDescription("Desc " + i);
            courseRepository.save(c);
        }

        Page<Course> page = courseService.findAll(PageRequest.of(0, 5));
        assertEquals(5, page.getContent().size());
        assertEquals(7, page.getTotalElements());
        assertEquals(2, page.getTotalPages());
    }

    @Test
    void shouldFindById() {
        Course c = new Course();
        c.setCourseName("Math");
        c.setCourseDescription("Math Desc");
        Course saved = courseRepository.save(c);

        Course found = courseService.findById(saved.getId());
        assertEquals("Math", found.getCourseName());
    }

    @Test
    void findByIdNotFoundThrows() {
        assertThrows(EntityNotFoundException.class, () ->
                courseService.findById(999L)
        );
    }

    @Test
    void shouldFindByCourseName() {
        Course c = new Course();
        c.setCourseName("Physics");
        c.setCourseDescription("Phys Desc");
        courseRepository.save(c);

        Course found = courseService.findByCourseName("Physics");
        assertEquals("Physics", found.getCourseName());
    }

    @Test
    void findByCourseNameNotFoundThrows() {
        assertThrows(EntityNotFoundException.class, () ->
                courseService.findByCourseName("Unknown")
        );
    }


    @Test
    void createCourseSucceeds() {
        Course c = new Course();
        c.setCourseName("Art");
        c.setCourseDescription("Art Desc");

        courseService.createCourse(c);
        assertTrue(courseRepository.existsByCourseName("Art"));
    }

    @Test
    void createCourseInvalidThrows() {
        Course c = new Course();

        assertThrows(DataIntegrityViolationException.class, () ->
                courseService.createCourse(c)
        );
    }


    @Test
    void deleteCourseByIdNotFoundThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                courseService.deleteCourseById(555L)
        );
    }

    @Test
    void updateCourseSucceeds() {
        Course c = new Course();
        c.setCourseName("Old");
        c.setCourseDescription("Old Desc");
        Course saved = courseRepository.save(c);

        Course update = new Course();
        update.setCourseName("New");
        update.setCourseDescription("New Desc");

        Course updated = courseService.updateCourse(saved.getId(), update);
        assertEquals("New", updated.getCourseName());
    }

    @Test
    void updateCourseNotFoundThrows() {
        Course update = new Course();
        update.setCourseName("X");
        update.setCourseDescription("Y");
        assertThrows(EntityNotFoundException.class, () ->
                courseService.updateCourse(999L, update)
        );
    }


    @Test
    void removeStudentFromCourseCourseNotFoundThrows() {
        assertThrows(EntityNotFoundException.class, () ->
                courseService.removeStudentFromCourse(student.getId(), 999L)
        );
    }



}
