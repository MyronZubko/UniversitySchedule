package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.StudentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.StudentRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.StudentTestDataFactory;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private RoleService roleService;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private StudentMapper studentMapper;
    @Mock
    private GroupService groupService;
    @InjectMocks
    private StudentService studentService;
    private Role studentRole;
    private Student inputStudent;

    @BeforeEach
    void setUp() {
        studentRole = Role.builder()
                .id(2L)
                .name("STUDENT")
                .build();

        inputStudent = StudentTestDataFactory.createDefaultStudent();
        inputStudent.setId(null);
    }

    @Test
    void createStudent_ShouldReturnsSavedStudent() {
        when(roleService.getByName("STUDENT")).thenReturn(studentRole);
        Student savedStudent = Student.builder()
                .id(100L)
                .userName(inputStudent.getUserName())
                .roles(Set.of(studentRole))
                .password("encodedPwd")
                .firstName(inputStudent.getFirstName())
                .lastName(inputStudent.getLastName())
                .group(inputStudent.getGroup())
                .courses(inputStudent.getCourses())
                .build();

        when(studentRepository.save(any(Student.class))).thenReturn(savedStudent);
        when(passwordEncoder.encode("password")).thenReturn("encodedPwd");
        Student result = studentService.createStudent(inputStudent);

        assertNotNull(result);
        assertEquals(100L, result.getId().longValue());
        assertTrue(result.getRoles().contains(studentRole));
        assertEquals("encodedPwd", result.getPassword());
        assertEquals(inputStudent.getUserName(), result.getUserName());
        verify(roleService, times(1)).getByName("STUDENT");
        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository, times(1)).save(captor.capture());
    }

    @Test
    void createStudent_WhenServiceReturnNull_ShouldThrowException() {
        when(roleService.getByName("STUDENT")).thenReturn(null);
        assertThrows(NullPointerException.class, () -> studentService.createStudent(inputStudent));
    }

    @Test
    void createStudent_WhenRepositoryThrowsDataException_ShouldPropagateException() {
        when(roleService.getByName("STUDENT")).thenReturn(studentRole);
        when(studentRepository.save(any(Student.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate key"));

        DataIntegrityViolationException ex = assertThrows(DataIntegrityViolationException.class,
                () -> studentService.createStudent(inputStudent));
        assertTrue(ex.getMessage().contains("Duplicate key"));

        verify(studentRepository, times(1)).save(any(Student.class));
        verifyNoMoreInteractions(studentRepository);

    }

    @Test
    void deleteById_ShouldDeleteStudent() {
        studentService.deleteById(34L);
        verify(studentRepository, times(1)).deleteById(34L);
    }

    @Test
    void deleteById_ShouldThrowException() {
        doThrow(new DataIntegrityViolationException("New exception")).when(studentRepository).deleteById(32L);
        assertThrows(DataIntegrityViolationException.class, () -> studentService.deleteById(32L));
        verify(studentRepository, times(1)).deleteById(32L);
    }

    @Test
    void updateStudent_ShouldReturnUpdatedStudent() {

        Student existingStudent = Student.builder()
                .id(100L)
                .userName("old_userName")
                .roles(Set.of(studentRole))
                .firstName("old_first Name")
                .lastName("old_lastName")
                .group(inputStudent.getGroup())
                .courses(Set.of())
                .build();


        Student updatedStudent = Student.builder()
                .id(100L)
                .userName(inputStudent.getUserName())
                .roles(Set.of(studentRole))
                .firstName(inputStudent.getFirstName())
                .lastName(inputStudent.getLastName())
                .group(inputStudent.getGroup())
                .courses(Set.of())
                .build();


        when(studentRepository.findById(100L)).thenReturn(Optional.of(existingStudent));
        Student result = studentService.updateStudent(100L, updatedStudent);
        assertEquals(updatedStudent.getUserName(), result.getUserName());
        assertEquals(updatedStudent.getFirstName(), result.getFirstName());
        assertEquals(updatedStudent.getLastName(), result.getLastName());
        assertEquals(100L, result.getId().longValue());
        verify(studentRepository).findById(100L);
        verifyNoMoreInteractions(studentRepository);
    }

    @Test
    void updateTeacher_WhenTeacherNotFound_ShouldThrowEntityNotFoundException() {

        when(studentRepository.findById(897L)).thenReturn(Optional.empty());
        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> studentService.updateStudent(897L, inputStudent));

        assertTrue(ex.getMessage().contains("Student with ID 897 not found"));

        verify(studentRepository).findById(897L);
        verify(studentRepository, never()).save(any());
        verifyNoMoreInteractions(studentRepository);
    }

    @Test
    void registerStudent_ShouldReturnMappedStudent() {
        Long groupId = 4L;
        String rawPass = "password";
        String encodedPass = "encodedPass";

        StudentFormDto inputDto = new StudentFormDto(
                "Ihor",
                "Vii",
                groupId,
                "ihor_vii",
                rawPass
        );

        Group group = new Group();
        Student expectedStudent = new Student();

        StudentFormDto secretDto = new StudentFormDto(
                "Ihor",
                "Vii",
                groupId,
                "ihor_vii",
                encodedPass
        );

        when(groupService.getReferenceById(groupId)).thenReturn(group);
        when(passwordEncoder.encode(rawPass)).thenReturn(encodedPass);
        when(studentMapper.toEntity(secretDto, group)).thenReturn(expectedStudent);

        Student actualStudent = studentService.registerStudent(inputDto);

        assertEquals(expectedStudent, actualStudent);

        verify(groupService).getReferenceById(groupId);
        verify(passwordEncoder).encode(rawPass);
        verify(studentMapper).toEntity(secretDto, group);
    }
}
