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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.GroupMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.GroupRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.DepartmentTestDataFactory;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.GroupTestDataFactory;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.TeacherTestDataFactory;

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
       GroupFormDto dto = GroupTestDataFactory.randomGroupFormDto();
       Department department = DepartmentTestDataFactory.createDefaultDepartment();
       department.setId(dto.departmentId());
       Teacher teacher = TeacherTestDataFactory.createDefaultTeacher();
       teacher.setId(dto.teacherId());

       Group group = Group.builder()
               .groupName(dto.groupName())
               .department(department)
               .academicAdvisor(teacher)
               .build();

       when(departmentService.getReferenceById(department.getId())).thenReturn(department);
       when(teacherService.getReferenceById(teacher.getId())).thenReturn(teacher);
       when(groupMapper.toEntity(dto, teacher, department)).thenReturn(group);
       when(groupRepository.save(group)).thenReturn(group);

        groupService.createGroup(dto);

        verify(groupRepository).save(group);
        verify(auditLogService).log(eq("Create group"), eq("Group: " + dto.groupName()), eq("Successfully create"));
    }

    @Test
    void createGroup_WhenRepositoryThrowsDataException_ShouldPropagateException() {
        GroupFormDto dto = GroupTestDataFactory.randomGroupFormDto();
        Department department = DepartmentTestDataFactory.createDefaultDepartment();
        Teacher teacher = TeacherTestDataFactory.createDefaultTeacher();

        Group group = Group.builder()
                .groupName(dto.groupName())
                .department(department)
                .academicAdvisor(teacher)
                .build();

        when(departmentService.getReferenceById(dto.departmentId())).thenReturn(department);
        when(teacherService.getReferenceById(dto.teacherId())).thenReturn(teacher);
        when(groupMapper.toEntity(dto, teacher, department)).thenReturn(group);

        when(groupRepository.save(group))
                .thenThrow(new DataIntegrityViolationException("Constraint violation"));

        DataIntegrityViolationException ex = assertThrows(
                DataIntegrityViolationException.class,
                () -> groupService.createGroup(dto)
        );

        assertTrue(ex.getMessage().contains("Constraint violation"));
        verify(groupRepository).save(group);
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
    void updateGroup_WhenFound_ShouldUpdatedGroup() {
        GroupUpdateDto dto = GroupTestDataFactory.randomGroupUpdateDto();
        Long groupId = dto.id();
        Department department = DepartmentTestDataFactory.createDefaultDepartment();
        department.setId(dto.departmentId());
        Group existing = GroupTestDataFactory.createDefaultGroup();

        when(departmentService.getReferenceById(dto.departmentId())).thenReturn(department);
        when(groupRepository.findById(groupId)).thenReturn(Optional.ofNullable(existing));

        groupService.updateGroup(groupId, dto);

        assertEquals(dto.groupName(), existing.getGroupName());
        assertEquals(department, existing.getDepartment());

        verify(departmentService).getReferenceById(eq(dto.departmentId()));
        verify(groupRepository).findById(eq(groupId));
        verify(auditLogService).log(eq("Update group"), eq("Group: " + groupId), eq("Success"));

        verifyNoMoreInteractions(groupRepository, departmentService, auditLogService);

    }

    @Test
    void updateGroup_WhenNotFound_ShouldThrowEntityNotFoundException() {
        GroupUpdateDto dto = GroupTestDataFactory.randomGroupUpdateDto();
        Long groupId = dto.id();
        Department department = DepartmentTestDataFactory.createDefaultDepartment();
        department.setId(dto.departmentId());
        Group existing = GroupTestDataFactory.createDefaultGroup();

        when(departmentService.getReferenceById(dto.departmentId())).thenReturn(department);

        when(groupRepository.findById(groupId)).thenReturn(Optional.empty());
        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> groupService.updateGroup(groupId, dto)
        );
        assertTrue(ex.getMessage().contains("Group with ID " + groupId + " not found"));
        verify(groupRepository).findById(groupId);
        verifyNoMoreInteractions(groupRepository);

    }

    @Test
    void changeAcademicAdvisor_ShouldUpdateAcademicAdvisor(){
        Long groupId = 1L;
        Long teacherId = 1L;
        Group group = GroupTestDataFactory.createDefaultGroup();
        group.setId(groupId);

        Teacher teacher = TeacherTestDataFactory.createDefaultTeacher();
        teacher.setId(teacherId);

        when(teacherService.getReferenceById(teacherId)).thenReturn(teacher);
        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));

        groupService.changeAcademicAdvisor(groupId, teacherId);

        assertEquals(teacher, group.getAcademicAdvisor());
        verify(teacherService).getReferenceById(eq(teacherId));
        verify(groupRepository).findById(eq(groupId));
        verify(auditLogService).log("Change Academic Advisor", "Group: " + groupId,
                "Success" );
    }

    @Test
    void changeAcademicAdvisor_ShouldThrowEntityNotFoundException() {
        Long groupId = 1L;
        Long teacherId = 1L;
        Group group = GroupTestDataFactory.createDefaultGroup();
        group.setId(groupId);

        Teacher teacher = TeacherTestDataFactory.createDefaultTeacher();
        teacher.setId(teacherId);

        when(teacherService.getReferenceById(teacherId)).thenReturn(teacher);
        when(groupRepository.findById(groupId)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                ()-> groupService.changeAcademicAdvisor(groupId,teacherId)
        );

        verify(teacherService).getReferenceById(teacherId);
        verify(groupRepository).findById(groupId);
        assertEquals("Failed to find group with ID: " + groupId, ex.getMessage());
        verifyNoMoreInteractions(groupRepository);
        verifyNoMoreInteractions(auditLogService);
    }
}
