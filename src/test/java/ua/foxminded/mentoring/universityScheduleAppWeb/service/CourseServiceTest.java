package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.CourseRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.StudentRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.CourseTestDataFactory;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.DepartmentTestDataFactory;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.TeacherTestDataFactory;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private DepartmentService departmentService;
    @Mock
    private CourseMapper courseMapper;

    @Mock
    private TeacherService teacherService;
    @InjectMocks
    private CourseService courseService;

    private Course inputCourse;

    @BeforeEach
    void setUp() {
        inputCourse = CourseTestDataFactory.createDefaultCourse();
        inputCourse.setId(null);
    }

    @Test
    void findByCourseName_WhenFound_ShouldReturnCourse() {
        String name = "Test Course";
        Course existing = Course.builder()
                .id(1L)
                .courseName(name)
                .courseDescription("Desc")
                .build();
        when(courseRepository.findByCourseName(name)).thenReturn(Optional.of(existing));
        Course result = courseService.findByCourseName(name);
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(name, result.getCourseName());
        verify(courseRepository).findByCourseName(name);
        verifyNoMoreInteractions(courseRepository);
    }

    @Test
    void findByCourseName_WhenNotFound_ShouldThrowEntityNotFoundException() {
        String name = "NonExistent";
        when(courseRepository.findByCourseName(name)).thenReturn(Optional.empty());
        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> courseService.findByCourseName(name)
        );
        assertTrue(ex.getMessage().contains("Course with Name " + name + " not found"));
        verify(courseRepository).findByCourseName(name);
        verifyNoMoreInteractions(courseRepository);
    }

    @Test
    void createCourse_ShouldCallSave() {
        TeacherViewDto teacherViewDto = new TeacherViewDto(
                1L,
                "Ivan",
                "ZJukonu",
                "Some Department");

        CourseFormDto dto = CourseFormDto.builder()
                .courseName("New course")
                .courseDescription("Course Description")
                .departmentId(1L)
                .teacherInstructor(Set.of(teacherViewDto))
                .build();

        Department department = new Department();
        department.setId(dto.departmentId());

        Course addedCourse = new Course();
        addedCourse.setId(10L);
        addedCourse.setCourseName(dto.courseName());
        addedCourse.setCourseDescription(dto.courseDescription());
        addedCourse.setDepartment(department);


        when(courseRepository.save(any(Course.class))).thenReturn(addedCourse);
        when(courseMapper.toEntity(any(CourseFormDto.class),any(Department.class))).thenReturn(addedCourse);
        when(departmentService.getReferenceById(1L)).thenReturn(department);

        courseService.createCourse(dto);
        verify(courseRepository).save(any(Course.class));
        verifyNoMoreInteractions(courseRepository);
    }

    @Test
    void deleteCourseById_ShouldCallDelete() {
        Long id = 5L;
        courseService.deleteCourseById(id);
        verify(courseRepository).deleteById(id);
        verifyNoMoreInteractions(courseRepository);
    }

    @Test
    void deleteCourseById_WhenNotFound_ShouldThrowEntityNotFoundException() {
        Long id = 7L;
        doThrow(new EmptyResultDataAccessException(1)).when(courseRepository).deleteById(id);
        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> courseService.deleteCourseById(id)
        );
        assertTrue(ex.getMessage().contains("Course with ID " + id + " not found"));
        verify(courseRepository).deleteById(id);
        verifyNoMoreInteractions(courseRepository);
    }

    @Test
    void deleteCourseById_WhenDataIntegrityViolationException_ShouldPropagateException() {
        Long id = 9L;
        doThrow(new DataIntegrityViolationException("FK constraint")).when(courseRepository).deleteById(id);
        DataIntegrityViolationException ex = assertThrows(
                DataIntegrityViolationException.class,
                () -> courseService.deleteCourseById(id)
        );
        assertTrue(ex.getMessage().contains("FK constraint"));
        verify(courseRepository).deleteById(id);
        verifyNoMoreInteractions(courseRepository);
    }

    @Test
    void updateCourseDescription_ShouldUpdateCourseDescription() {
        CourseUpdateDto dto = CourseTestDataFactory.createRandomCourseUpdateDto();
        Long courseId = dto.id();
        Department department = DepartmentTestDataFactory.createDefaultDepartment();
        department.setId(dto.departmentId());

        Course course = CourseTestDataFactory.createDefaultCourse();
        course.setId(dto.id());

        when(departmentService.getReferenceById(dto.departmentId())).thenReturn(department);
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));

        courseService.updateCourseDescription(courseId, dto);

        assertEquals(course.getCourseName(), dto.courseName());
        assertEquals(course.getCourseDescription(), dto.courseDescription());
        assertEquals(course.getDepartment(), department);

        verify(departmentService).getReferenceById(dto.departmentId());
        verify(courseRepository).findById(courseId);
        verify(auditLogService).log(eq("Update course description"),
                eq("ID " + courseId + ", Name: " + dto.courseName()),
                eq("Success"));


    }

    @Test
    void updateCourse_WhenNotFound_ShouldThrowEntityNotFoundException() {
        CourseUpdateDto dto = CourseTestDataFactory.createRandomCourseUpdateDto();
        Long courseId = dto.id();

        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> courseService.updateCourseDescription(courseId, dto)
        );

        assertTrue(ex.getMessage().contains("Course with ID " + courseId + " not found"));

        verify(courseRepository).findById(courseId);
        verifyNoMoreInteractions(courseRepository);
        verifyNoInteractions(departmentService);
        verifyNoInteractions(auditLogService);
    }



    @Test
    void addStudentToCourse_WhenAlreadyEnrolled_ShouldDoNothing() {
        Long studentId = 4L;
        Long courseId = 5L;

        when(courseRepository.existsByIdAndStudentsId(courseId, studentId)).thenReturn(true);
        courseService.addStudentToCourse(courseId, studentId );
        verify(courseRepository).existsByIdAndStudentsId(courseId, studentId);

        verify(courseRepository, never()).findById(anyLong());
        verify(studentRepository, never()).getReferenceById(anyLong());
    }

    @Test
    void addStudentToCourse_whenStudentNotEnrolledAndCourseExists_thenEnrollStudent() {
        Long studentId = 2L;
        Long courseId = 20L;

        Student realStudent = new Student();
        realStudent.setId(studentId);
        Course realCourse = new Course();
        realCourse.setId(courseId);

        Set<Student> emptySet = new HashSet<>();
        realCourse.setStudents(emptySet);

        when(studentRepository.getReferenceById(studentId)).thenReturn(realStudent);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(realCourse));

        courseService.addStudentToCourse(studentId, courseId);

        assertTrue(realCourse.getStudents().contains(realStudent));
    }

    @Test
    void removeStudentFromCourse_WhenNotEnrolled_ShouldDoNothing() {
        Long studentId = 8L;
        Long courseId = 9L;

        Student student = Student.builder().id(studentId).build();
        Course course = Course.builder()
                .id(courseId)
                .courseName("Dummy")
                .courseDescription("Dummy")
                .students(new HashSet<>())
                .build();

        when(studentRepository.getReferenceById(studentId)).thenReturn(student);
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));

        when(courseRepository.existsByIdAndStudentsId(courseId, studentId)).thenReturn(false);

        courseService.removeStudentFromCourse(studentId, courseId);

        InOrder inOrder = inOrder(studentRepository, courseRepository);
        inOrder.verify(studentRepository).getReferenceById(studentId);
        inOrder.verify(courseRepository).findById(courseId);
        inOrder.verify(courseRepository).existsByIdAndStudentsId(courseId, studentId);

        verifyNoMoreInteractions(courseRepository, studentRepository);
    }

    @Test
    void removeStudentFromCourse_WhenCourseNotFound_ShouldThrowEntityNotFoundException() {
        Long studentId = 10L;
        Long courseId = 11L;
        when(studentRepository.getReferenceById(studentId)).thenReturn(Student.builder().id(studentId).build());
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());
        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> courseService.removeStudentFromCourse(studentId, courseId)
        );
        assertTrue(ex.getMessage().contains("Course with ID " + courseId + " not found"));
        verify(studentRepository).getReferenceById(studentId);
        verify(courseRepository).findById(courseId);
        verifyNoMoreInteractions(courseRepository, studentRepository);

    }

    @Test
    void removeStudentFromCourse_WhenStudentEnrolled_thenRemoveStudent() {
        Long studentId = 42L;
        Long courseId = 100L;

        Student student = new Student();
        student.setId(studentId);
        student.setCourses(new HashSet<>());

        Course course = new Course();
        course.setId(courseId);
        course.setCourseName("Test Course");
        course.setCourseDescription("Test Description");
        course.setStudents(new HashSet<>());

        course.addStudent(student);

        assertTrue(course.getStudents().contains(student),
                "Precondition: course should contain the student");
        assertTrue(student.getCourses().contains(course),
                "Precondition: student should contain the course");

        when(studentRepository.getReferenceById(studentId)).thenReturn(student);
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));

        when(courseRepository.existsByIdAndStudentsId(courseId, studentId)).thenReturn(true);

        courseService.removeStudentFromCourse(studentId, courseId);

        assertFalse(course.getStudents().contains(student),
                "After removal, course should no longer contain the student");
        assertFalse(student.getCourses().contains(course),
                "After removal, student should no longer contain the course");

        verify(studentRepository).getReferenceById(studentId);
        verify(courseRepository).findById(courseId);
        verify(courseRepository).existsByIdAndStudentsId(courseId, studentId);
    }

    @Test
    void updateTeacherInCourse_ShouldUpdate() {

        Course course = CourseTestDataFactory.createRandomCourse();

        Set<Long> teachersInstructorsId = CourseTestDataFactory.createRandomSetLong(3);
        Set<Teacher> teachers = new HashSet<>();

        for (Long id : teachersInstructorsId){
            Teacher teacher = TeacherTestDataFactory.createRandomTeacherSetId(id);
            when(teacherService.getReferenceById(id)).thenReturn(teacher);
            teachers.add(teacher);
        }

        when(courseRepository.findById(course.getId())).thenReturn(Optional.of(course));

        courseService.updateTeachersInCourse(course.getId(), teachersInstructorsId);

        assertEquals(teachers, course.getTeacherInstructor());
        verify(courseRepository).findById(course.getId());
        for (Long id : teachersInstructorsId) {
            verify(teacherService).getReferenceById(id);
        }
        verify(auditLogService).log(eq("Update teachers in Course"),
                eq("Course ID: " + course.getId()),
                eq("Success"));

    }

    @Test
    void updateTeacherInCourse_ShouldThrowEntityNotFoundException() {
        Long courseId = 25L;
        Set<Long> teacherIds = CourseTestDataFactory.createRandomSetLong(3);
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> courseService.updateTeachersInCourse(courseId, teacherIds)
        );

        assertEquals(ex.getMessage(), "Course with ID " + courseId + " not found");
        verify(courseRepository).findById(courseId);
        verifyNoMoreInteractions(auditLogService);

    }
}
