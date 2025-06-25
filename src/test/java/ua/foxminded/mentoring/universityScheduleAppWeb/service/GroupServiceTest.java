package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.GroupMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.GroupRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.GroupTestDataFactory;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GroupServiceTest {
    @Mock
    private GroupRepository groupRepository;
    @Mock
    private AuditLogService auditLogService;

    @Mock
    private DepartmentService departmentService;
    @Mock
    private TeacherService teacherService;
    @Mock
    private GroupMapper groupMapper;
    @InjectMocks
    private GroupService groupService;
    private Group inputGroup;

    @BeforeEach
    void setUp() {
        inputGroup = GroupTestDataFactory.createDefaultGroup();
        inputGroup.setId(null);
    }

    @Test
    void findGroupById_WhenFound_ShouldReturnGroup() {
        Long id = 5L;
        Group existing = Group.builder()
                .id(id)
                .groupName("ZZ-11")
                .academicAdvisor(Teacher.builder().id(3L).build())
                .department(Department.builder().id(4L).build())
                .build();
        when(groupRepository.findById(id)).thenReturn(Optional.of(existing));
        Group result = groupService.findGroupById(id);
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("ZZ-11", result.getGroupName());
        verify(groupRepository).findById(id);
        verifyNoMoreInteractions(groupRepository);
    }

    @Test
    void findGroupById_WhenNotFound_ShouldThrowEntityNotFoundException() {
        Long id = 7L;
        when(groupRepository.findById(id)).thenReturn(Optional.empty());
        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> groupService.findGroupById(id)
        );
        assertTrue(ex.getMessage().contains("Failed to find group with ID: " + id));
        verify(groupRepository).findById(id);
        verifyNoMoreInteractions(groupRepository);
    }

    @Test
    void existsById_ShouldReturnTrue_WhenExists() {
        Long id = 10L;
        when(groupRepository.existsById(id)).thenReturn(true);
        assertTrue(groupService.existsById(id));
        verify(groupRepository).existsById(id);
        verifyNoMoreInteractions(groupRepository);
    }

    @Test
    void existsById_ShouldReturnFalse_WhenNotExists() {
        Long id = 12L;
        when(groupRepository.existsById(id)).thenReturn(false);
        assertFalse(groupService.existsById(id));
        verify(groupRepository).existsById(id);
        verifyNoMoreInteractions(groupRepository);
    }

    @Test
    void createGroup_ShouldReturnSavedGroup() {
        Group saved = Group.builder()
                .id(20L)
                .groupName(inputGroup.getGroupName())
                .academicAdvisor(inputGroup.getAcademicAdvisor())
                .department(inputGroup.getDepartment())
                .build();
        when(groupRepository.save(any(Group.class))).thenReturn(saved);
        Group result = groupService.createGroup(inputGroup);
        assertNotNull(result);
        assertEquals(20L, result.getId());
        assertEquals("ZZ-11", result.getGroupName());
        verify(groupRepository).save(any(Group.class));
        verifyNoMoreInteractions(groupRepository);
    }

    @Test
    void createGroup_WhenRepositoryThrowsDataException_ShouldPropagateException() {
        when(groupRepository.save(any(Group.class)))
                .thenThrow(new DataIntegrityViolationException("Constraint violation"));
        DataIntegrityViolationException ex = assertThrows(
                DataIntegrityViolationException.class,
                () -> groupService.createGroup(inputGroup)
        );
        assertTrue(ex.getMessage().contains("Constraint violation"));
        verify(groupRepository).save(any(Group.class));
        verifyNoMoreInteractions(groupRepository);
    }

    @Test
    void deleteGroup_ShouldDeleteGroup() {
        Long id = 15L;
        groupService.deleteGroup(id);
        verify(groupRepository).deleteById(id);
        verifyNoMoreInteractions(groupRepository);
    }

    @Test
    void deleteGroup_WhenNotFound_ShouldThrowEntityNotFoundException() {
        Long id = 18L;
        doThrow(new EmptyResultDataAccessException(1)).when(groupRepository).deleteById(id);
        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> groupService.deleteGroup(id)
        );
        assertTrue(ex.getMessage().contains("Group with ID " + id + " not found"));
        verify(groupRepository).deleteById(id);
        verifyNoMoreInteractions(groupRepository);
    }

    @Test
    void deleteGroup_WhenDataIntegrityViolationException_ShouldPropagateException() {
        Long id = 22L;
        doThrow(new DataIntegrityViolationException("FK constraint")).when(groupRepository).deleteById(id);
        DataIntegrityViolationException ex = assertThrows(
                DataIntegrityViolationException.class,
                () -> groupService.deleteGroup(id)
        );
        assertTrue(ex.getMessage().contains("FK constraint"));
        verify(groupRepository).deleteById(id);
        verifyNoMoreInteractions(groupRepository);
    }

    @Test
    void updateGroup_WhenFound_ShouldReturnUpdatedGroup() {
        Long id = 25L;
        Group existing = Group.builder()
                .id(id)
                .groupName("OldGroup")
                .academicAdvisor(Teacher.builder().id(5L).build())
                .department(Department.builder().id(6L).build())
                .build();
        Group updatedData = Group.builder()
                .groupName("NewGroup")
                .academicAdvisor(Teacher.builder().id(7L).build())
                .department(Department.builder().id(8L).build())
                .build();
        when(groupRepository.findById(id)).thenReturn(Optional.of(existing));
        Group result = groupService.updateGroup(id, updatedData);
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("NewGroup", result.getGroupName());
        assertEquals(7L, result.getAcademicAdvisor().getId());
        assertEquals(8L, result.getDepartment().getId());
        verify(groupRepository).findById(id);
        verifyNoMoreInteractions(groupRepository);
    }

    @Test
    void updateGroup_WhenNotFound_ShouldThrowEntityNotFoundException() {
        Long id = 30L;
        when(groupRepository.findById(id)).thenReturn(Optional.empty());
        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> groupService.updateGroup(id, inputGroup)
        );
        assertTrue(ex.getMessage().contains("Group with ID " + id + " not found"));
        verify(groupRepository).findById(id);
        verifyNoMoreInteractions(groupRepository);
    }

    @Test
    void registerGroup_ShouldReturnMappedGroup(){
        Long departmentId = 1L;
        Long teacherId = 4L;

        GroupFormDto dto = new GroupFormDto("FF-11", departmentId, teacherId);

        Department department = new Department();
        Teacher teacher = new Teacher();

        Group expectedGroup = new Group();

        when(departmentService.getReferenceById(departmentId)).thenReturn(department);
        when(teacherService.getReferenceById(teacherId)).thenReturn(teacher);
        when(groupMapper.toEntity(dto, teacher, department)).thenReturn(expectedGroup);

        Group actualGroup = groupService.registerGroup(dto);

        assertEquals(expectedGroup, actualGroup);
        verify(departmentService).getReferenceById(departmentId);
        verify(teacherService).getReferenceById(teacherId);
        verify(groupMapper).toEntity(dto, teacher, department);

    }
}
