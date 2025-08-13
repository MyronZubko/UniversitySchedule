package ua.foxminded.mentoring.universityScheduleAppWeb.service;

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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentRegistrationDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.StudentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.StudentRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.GroupTestDataFactory;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.RoleTestDataFactory;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.StudentTestDataFactory;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentCaptor.forClass;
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

    @Test
    void createStudent_ShouldSavedStudent() {
        StudentFormDto dto = StudentTestDataFactory.createRandomStudentFormDto();
        Group group = GroupTestDataFactory.createDefaultGroup();
        Role studentRole = RoleTestDataFactory.createStudentRole();
        String encodedPass = "encodedPass";

        Student mappedStudent = Student.builder()
                .userName(dto.userName())
                .firstName(dto.firstName())
                .lastName(dto.lastName())
                .password(dto.password())
                .group(group)
                .build();

        when(groupService.getReferenceById(dto.groupId())).thenReturn(group);
        when(roleService.getByName("STUDENT")).thenReturn(studentRole);
        when(passwordEncoder.encode(dto.password())).thenReturn(encodedPass);
        when(studentMapper.toEntity(dto, group)).thenReturn(mappedStudent);
        when(studentRepository.save(any(Student.class))).thenReturn(mappedStudent);

        when(studentRepository.save(mappedStudent)).thenAnswer(invocation -> {
            mappedStudent.setId(42L);
            return mappedStudent;
        });

        studentService.createStudent(dto);

        ArgumentCaptor<Student> studentCaptor = forClass(Student.class);
        verify(studentRepository).save(studentCaptor.capture());

        Student captured = studentCaptor.getValue();
        assertEquals(dto.userName(), captured.getUserName());
        assertEquals(dto.firstName(), captured.getFirstName());
        assertEquals(dto.lastName(), captured.getLastName());
        assertEquals(group, captured.getGroup());
        assertEquals(Set.of(studentRole), captured.getRoles());
        assertEquals(encodedPass, captured.getPassword());
    }

    @Test
    void createStudent_WhenServiceReturnNull_ShouldThrowException() {
        StudentFormDto dto = StudentTestDataFactory.createRandomStudentFormDto();
        when(roleService.getByName("STUDENT")).thenReturn(null);
        assertThrows(NullPointerException.class, () -> studentService.createStudent(dto));
    }

    @Test
    void createStudent_WhenRepositoryThrowsDataException_ShouldPropagateException() {
        StudentFormDto dto = StudentTestDataFactory.createRandomStudentFormDto();
        Group group = GroupTestDataFactory.createDefaultGroup();
        Role studentRole = RoleTestDataFactory.createStudentRole();
        String encodedPass = "encodedPass";

        Student mappedStudent = Student.builder()
                .userName(dto.userName())
                .firstName(dto.firstName())
                .lastName(dto.lastName())
                .password(dto.password())
                .group(group)
                .build();

        when(groupService.getReferenceById(dto.groupId())).thenReturn(group);
        when(roleService.getByName("STUDENT")).thenReturn(studentRole);
        when(passwordEncoder.encode(dto.password())).thenReturn(encodedPass);
        when(studentMapper.toEntity(dto, group)).thenReturn(mappedStudent);
        when(studentRepository.save(any(Student.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate key"));

        DataIntegrityViolationException ex = assertThrows(DataIntegrityViolationException.class,
                () -> studentService.createStudent(dto));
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
    void updateStudent_ShouldUpdateStudentSuccessfully() {

        Group group = GroupTestDataFactory.createDefaultGroup();
        Student existing = StudentTestDataFactory.createRandomStudent();
        StudentUpdateDto dto = StudentTestDataFactory.createRandomStudentUpdateDto();

        when(studentRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(groupService.getReferenceById(dto.groupId())).thenReturn(group);

        studentService.updateStudent(existing.getId(), dto);

        assertEquals(dto.firstName(), existing.getFirstName());
        assertEquals(dto.lastName(), existing.getLastName());
        assertEquals(group, existing.getGroup());

    }
    @Test
    void registryStudent_ShouldSavedStudent() {
        StudentRegistrationDto dto = StudentTestDataFactory.createRandomStudentRegistrationDto();
        Role studentRole = RoleTestDataFactory.createStudentRole();
        String encodedPass = "encodedPass";

        Student mappedStudent = Student.builder()
                .userName(dto.userName())
                .firstName(dto.firstName())
                .lastName(dto.lastName())
                .password(dto.password())
                .build();


        when(roleService.getByName("STUDENT")).thenReturn(studentRole);
        when(passwordEncoder.encode(dto.password())).thenReturn(encodedPass);
        when(studentMapper.toEntity(dto, null)).thenReturn(mappedStudent);

        when(studentRepository.save(mappedStudent)).thenAnswer(invocation -> {
            mappedStudent.setId(42L);
            return mappedStudent;
        });

        studentService.registryStudent(dto);

        ArgumentCaptor<Student> studentCaptor = forClass(Student.class);
        verify(studentRepository).save(studentCaptor.capture());

        Student captured = studentCaptor.getValue();
        assertEquals(dto.userName(), captured.getUserName());
        assertEquals(dto.firstName(), captured.getFirstName());
        assertEquals(dto.lastName(), captured.getLastName());
        assertEquals(Set.of(studentRole), captured.getRoles());
        assertEquals(encodedPass, captured.getPassword());
    }
}
