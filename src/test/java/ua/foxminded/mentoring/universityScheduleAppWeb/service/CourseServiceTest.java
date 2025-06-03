package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.CourseRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.StudentRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.CourseTestDataFactory;

import java.util.Optional;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    @Spy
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
        when(courseRepository.save(any(Course.class))).thenReturn(inputCourse);
        courseService.createCourse(inputCourse);
        verify(courseRepository).save(any(Course.class));
        verifyNoMoreInteractions(courseRepository);
    }

    @Test
    void createCourse_WhenRepositoryThrowsDataException_ShouldPropagateException() {
        when(courseRepository.save(any(Course.class)))
                .thenThrow(new DataIntegrityViolationException("Constraint violation"));
        DataIntegrityViolationException ex = assertThrows(
                DataIntegrityViolationException.class,
                () -> courseService.createCourse(inputCourse)
        );
        assertTrue(ex.getMessage().contains("Constraint violation"));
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
    void updateCourse_WhenFound_ShouldReturnUpdatedCourse() {
        Long id = 11L;
        Course existing = Course.builder()
                .id(id)
                .courseName("OldName")
                .courseDescription("OldDesc")
                .build();
        Course updatedData = Course.builder()
                .courseName("NewName")
                .courseDescription("NewDesc")
                .build();
        when(courseRepository.findById(id)).thenReturn(Optional.of(existing));
        Course result = courseService.updateCourse(id, updatedData);
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("NewName", result.getCourseName());
        assertEquals("NewDesc", result.getCourseDescription());
        verify(courseRepository).findById(id);
        verifyNoMoreInteractions(courseRepository);
    }

    @Test
    void updateCourse_WhenNotFound_ShouldThrowEntityNotFoundException() {
        Long id = 13L;
        when(courseRepository.findById(id)).thenReturn(Optional.empty());
        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> courseService.updateCourse(id, inputCourse)
        );
        assertTrue(ex.getMessage().contains("Course with ID " + id + " not found"));
        verify(courseRepository).findById(id);
        verifyNoMoreInteractions(courseRepository);
    }



    @Test
    void addStudentToCourse_WhenAlreadyEnrolled_ShouldDoNothing() {
        Long studentId = 4L;
        Long courseId = 5L;
        doReturn(true).when(courseService).isStudentEnrolledInCourse(studentId, courseId);
        courseService.addStudentToCourse(studentId, courseId);
        verify(courseService).isStudentEnrolledInCourse(studentId, courseId);
        verifyNoMoreInteractions(courseRepository, studentRepository);
    }


    @Test
    void removeStudentFromCourse_WhenNotEnrolled_ShouldDoNothing() {
        Long studentId = 8L;
        Long courseId = 9L;
        Student student = Student.builder().id(studentId).build();
        when(studentRepository.getReferenceById(studentId)).thenReturn(student);
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(new Course()));
        doReturn(false).when(courseService).isStudentEnrolledInCourse(courseId, studentId);
        courseService.removeStudentFromCourse(studentId, courseId);
        verify(studentRepository).getReferenceById(studentId);
        verify(courseRepository).findById(courseId);
        verify(courseService).isStudentEnrolledInCourse(courseId, studentId);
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


}
