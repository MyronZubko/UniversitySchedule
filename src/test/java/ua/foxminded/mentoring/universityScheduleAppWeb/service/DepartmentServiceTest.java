package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.DepartmentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.DepartmentRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.DepartmentTestDataFactory;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private DepartmentMapper departmentMapper;
    @InjectMocks
    private DepartmentService departmentService;
    private Department inputDepartment;

    @BeforeEach
    void setUp() {
        inputDepartment = DepartmentTestDataFactory.createDefaultDepartment();
        inputDepartment.setId(null);
    }

    @Test
    void createDepartment_ShouldReturnSavedDepartment() {
        DepartmentFormDto dto = DepartmentTestDataFactory.createRandomDepartmentFormDto();
        Department department = Department.builder()
                .departmentName(dto.departmentName())
                .departmentDescription(dto.departmentDescription())
                .build();

        when(departmentMapper.toEntity(dto)).thenReturn(department);
        when(departmentRepository.save(any(Department.class))).thenReturn(department);
        departmentService.createDepartment(dto);

        ArgumentCaptor<Department> captor = ArgumentCaptor.forClass(Department.class);
        verify(departmentRepository, times(1)).save(captor.capture());

        Department sevedDepartment = captor.getValue();
        assertEquals(sevedDepartment.getDepartmentName(), dto.departmentName());
        assertEquals(sevedDepartment.getDepartmentDescription(), dto.departmentDescription());
    }

    @Test
    void createDepartment_WhenRepositoryThrowsDataException_ShouldPropagateException() {

        DepartmentFormDto dto = DepartmentTestDataFactory.createRandomDepartmentFormDto();
        Department department = Department.builder()
                .departmentName(dto.departmentName())
                .departmentDescription(dto.departmentDescription())
                .build();

        when(departmentMapper.toEntity(dto)).thenReturn(department);
        when(departmentRepository.save(any(Department.class)))

                .thenThrow(new DataIntegrityViolationException("Constraint violation"));
        DataIntegrityViolationException ex = assertThrows(
                DataIntegrityViolationException.class,
                () -> departmentService.createDepartment(dto)
        );
        assertTrue(ex.getMessage().contains("Constraint violation"));
        verify(departmentRepository).save(any(Department.class));
        verifyNoMoreInteractions(departmentRepository);
    }

    @Test
    void updateDepartment_WhenFound_ShouldReturnUpdatedDepartment() {
        Long id = 5L;
        Department existing = Department.builder()
                .id(id)
                .departmentName("OldName")
                .departmentDescription("OldDesc")
                .build();
        Department updatedData = Department.builder()
                .departmentName("NewName")
                .departmentDescription("NewDesc")
                .build();
        when(departmentRepository.findById(id)).thenReturn(Optional.of(existing));
        departmentService.updateDepartment(id, updatedData);

        ArgumentCaptor<Department> captor = ArgumentCaptor.forClass(Department.class);
        verify(departmentRepository, times(1)).save(captor.capture());
        Department updatedDepartment = captor.getValue();

        assertNotNull(updatedDepartment);
        assertEquals(id, updatedDepartment.getId());
        assertEquals("NewName", updatedDepartment.getDepartmentName());
        assertEquals("NewDesc", updatedDepartment.getDepartmentDescription());
        verify(departmentRepository).findById(id);
        verifyNoMoreInteractions(departmentRepository);

    }
    @Test
    void updateDepartment_WhenNotFound_ShouldThrowEntityNotFoundException() {
        Long id = 8L;
        when(departmentRepository.findById(id)).thenReturn(Optional.empty());
        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> departmentService.updateDepartment(id, inputDepartment)
        );
        assertTrue(ex.getMessage().contains("Department with ID " + id + " not found"));
        verify(departmentRepository).findById(id);
        verifyNoMoreInteractions(departmentRepository);
    }

    @Test
    void deleteDepartment_ShouldDeleteDepartment() {
        Long id = 10L;
        departmentService.deleteDepartment(id);
        verify(departmentRepository).deleteById(id);
        verifyNoMoreInteractions(departmentRepository);
    }

    @Test
    void deleteDepartment_WhenNotFound_ShouldThrowEntityNotFoundException() {
        Long id = 12L;
        doThrow(new EmptyResultDataAccessException(1)).when(departmentRepository).deleteById(id);
        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> departmentService.deleteDepartment(id)
        );
        assertTrue(ex.getMessage().contains("Department with ID " + id + " not found"));
        verify(departmentRepository).deleteById(id);
        verifyNoMoreInteractions(departmentRepository);
    }

    @Test
    void deleteDepartment_WhenDataIntegrityViolationException_ShouldPropagateException() {
        Long id = 15L;
        doThrow(new DataIntegrityViolationException("FK constraint")).when(departmentRepository).deleteById(id);
        DataIntegrityViolationException ex = assertThrows(
                DataIntegrityViolationException.class,
                () -> departmentService.deleteDepartment(id)
        );
        assertTrue(ex.getMessage().contains("FK constraint"));
        verify(departmentRepository).deleteById(id);
        verifyNoMoreInteractions(departmentRepository);
    }
}
