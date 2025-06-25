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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.TeacherMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.TeacherRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.TeacherTestDataFactory;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TeacherServiceTest {

    @Mock
    private TeacherRepository teacherRepository;
    @Mock
    private RoleService roleService;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private TeacherMapper teacherMapper;
    @Mock
    private DepartmentService departmentService;
    @InjectMocks
    private TeacherService teacherService;
    private Role teacherRole;
    private Teacher inputTeacher;

    @BeforeEach
    void setUp() {
        teacherRole = Role.builder()
                .id(1L)
                .name("TEACHER")
                .build();

        inputTeacher = TeacherTestDataFactory.createDefaultTeacher();
        inputTeacher.setId(null);
    }

    @Test
    void createTeacher_ShouldReturnsSavedTeacher() {
        when(roleService.getByName("TEACHER")).thenReturn(teacherRole);

        Teacher savedInstance = Teacher.builder()
                .id(100L)
                .userName(inputTeacher.getUserName())
                .roles(Set.of(teacherRole))
                .password("encodedPwd")
                .firstName(inputTeacher.getFirstName())
                .lastName(inputTeacher.getLastName())
                .department(inputTeacher.getDepartment())
                .courses(inputTeacher.getCourses())
                .build();

        when(teacherRepository.save(any(Teacher.class))).thenReturn(savedInstance);
        when(passwordEncoder.encode("password")).thenReturn("encodedPwd");
        Teacher result = teacherService.createTeacher(inputTeacher);

        assertNotNull(result);
        assertEquals(100L, result.getId().longValue());
        assertTrue(result.getRoles().contains(teacherRole));
        assertEquals("encodedPwd", result.getPassword());
        assertEquals(inputTeacher.getUserName(), result.getUserName());

        verify(roleService, times(1)).getByName("TEACHER");

        ArgumentCaptor<Teacher> captor = ArgumentCaptor.forClass(Teacher.class);
        verify(teacherRepository, times(1)).save(captor.capture());

    }

    @Test
    void createTeacher_WhenServiceReturnNull_ShouldThrowAppropriateException() {
        when(roleService.getByName("TEACHER")).thenReturn(null);
        assertThrows(NullPointerException.class, () -> teacherService.createTeacher(inputTeacher));
    }

    @Test
    void createTeacher_WhenRepositoryThrowsDataException_ShouldPropagateException() {
        when(roleService.getByName("TEACHER")).thenReturn(teacherRole);
        when(teacherRepository.save(any(Teacher.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate key"));

        DataIntegrityViolationException ex = assertThrows(DataIntegrityViolationException.class,
                () -> teacherService.createTeacher(inputTeacher));
        assertTrue(ex.getMessage().contains("Duplicate key"));

        verify(teacherRepository, times(1)).save(any(Teacher.class));
        verifyNoMoreInteractions(teacherRepository);

    }

    @Test
    void deleteById_ShouldDeleteTeacher() {
        teacherService.deleteById(12L);
        verify(teacherRepository, times(1)).deleteById(12L);
    }

    @Test
    void deleteById_ShouldThrowAppropriateException() {

        doThrow(new DataIntegrityViolationException("New exception")).when(teacherRepository).deleteById(12L);
        assertThrows(DataIntegrityViolationException.class, () -> teacherService.deleteById(12L));
        verify(teacherRepository, times(1)).deleteById(12L);
    }

    @Test
    void updateTeacher_ShouldReturnUpdatedTeacher() {

        Teacher existingTeacher = Teacher.builder()
                .id(100L)
                .userName("old_username")
                .roles(Set.of(teacherRole))
                .firstName("Oleh")
                .lastName("Karpa")
                .department(inputTeacher.getDepartment())
                .courses(inputTeacher.getCourses())
                .build();

        Teacher updatedTeacher = Teacher.builder()
                .id(100L)
                .userName(inputTeacher.getUserName())
                .roles(Set.of(teacherRole))
                .firstName(inputTeacher.getFirstName())
                .lastName(inputTeacher.getLastName())
                .build();

        when(teacherRepository.findById(100L)).thenReturn(Optional.of(existingTeacher));

        Teacher result = teacherService.updateTeacher(100L, updatedTeacher);

        assertEquals(updatedTeacher.getUserName(), result.getUserName());
        assertEquals(updatedTeacher.getFirstName(), result.getFirstName());
        assertEquals(updatedTeacher.getLastName(), result.getLastName());
        assertEquals(100L, result.getId().longValue());
        verify(teacherRepository).findById(100L);
        verifyNoMoreInteractions(teacherRepository);
    }

    @Test
    void updateTeacher_WhenTeacherNotFound_ShouldThrowEntityNotFoundException() {

        when(teacherRepository.findById(897L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> teacherService.updateTeacher(897L, inputTeacher));

        assertTrue(ex.getMessage().contains("Teacher with ID 897 not found"));

        verify(teacherRepository).findById(897L);
        verify(teacherRepository, never()).save(any());
        verifyNoMoreInteractions(teacherRepository);
    }

    @Test
    void findByFirstNameAndLastName_WhenFound_ShouldReturnTeacher() {

        String firstName = "Oleh";
        String lastName = "Karpa";
        Teacher existing = Teacher.builder()
                .id(42L)
                .firstName(firstName)
                .lastName(lastName)
                .userName("oleh.karpa")
                .build();

        when(teacherRepository.findByFirstNameAndLastName(firstName, lastName))
                .thenReturn(Optional.of(existing));

        Teacher result = teacherService.findByFirstNameAndLastName(firstName, lastName);

        assertNotNull(result);
        assertEquals(42L, result.getId());
        assertEquals(firstName, result.getFirstName());
        assertEquals(lastName, result.getLastName());
        verify(teacherRepository).findByFirstNameAndLastName(firstName, lastName);
        verifyNoMoreInteractions(teacherRepository);
    }

    @Test
    void findByFirstNameAndLastName_WhenNotFound_ShouldThrowEntityNotFoundException() {

        String firstName = "Non";
        String lastName = "Existent";
        when(teacherRepository.findByFirstNameAndLastName(firstName, lastName))
                .thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> teacherService.findByFirstNameAndLastName(firstName, lastName)
        );
        String expectedMessage = "Teacher with Name " + firstName + lastName + "not found";
        assertTrue(ex.getMessage().contains(expectedMessage),
                "Expected exception message to contain: " + expectedMessage + " but was: " + ex.getMessage() + "");

        verify(teacherRepository).findByFirstNameAndLastName(firstName, lastName);
        verifyNoMoreInteractions(teacherRepository);
    }

    @Test
    void registerTeacher_shouldReturnMappedTeacher() {
        Long departmentId = 5L;
        String rawPassword = "teach123";
        String encodedPassword = "ENCODED_teach123";

        TeacherFormDto inputDto = new TeacherFormDto(
                "Anna",
                "Smith",
                departmentId,
                "asmith",
                rawPassword
        );

        Department department = new Department();
        Teacher expectedTeacher = new Teacher();

        TeacherFormDto secureDto = new TeacherFormDto(
                "Anna",
                "Smith",
                departmentId,
                "asmith",
                encodedPassword
        );

        when(departmentService.getReferenceById(departmentId)).thenReturn(department);
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(teacherMapper.toEntity(secureDto, department)).thenReturn(expectedTeacher);

        Teacher actualTeacher = teacherService.registerTeacher(inputDto);

        assertEquals(expectedTeacher, actualTeacher);
        verify(departmentService).getReferenceById(departmentId);
        verify(passwordEncoder).encode(rawPassword);
        verify(teacherMapper).toEntity(secureDto, department);
    }

}

