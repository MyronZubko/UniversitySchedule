package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.DepartmentRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.DepartmentTestDataFactory;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private AuditLogService auditLogService;
    @InjectMocks
    private DepartmentService departmentService;
    private Department inputDepartment;

    @BeforeEach
    void setUp() {
        inputDepartment = DepartmentTestDataFactory.createDefaultDepartment();
        inputDepartment.setId(null);
    }

    @Test
    void findByDepartmentName_WhenFound_ShouldReturnDepartment() {
        String name = "Computer Science";
        Department existing = Department.builder()
                .id(1L)
                .departmentName(name)
                .departmentDescription("Desc")
                .build();
        when(departmentRepository.findByDepartmentName(name)).thenReturn(Optional.of(existing));
        Department result = departmentService.findByDepartmentName(name);
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(name, result.getDepartmentName());
        verify(departmentRepository).findByDepartmentName(name);
        verifyNoMoreInteractions(departmentRepository);
    }

    @Test
    void findByDepartmentName_WhenNotFound_ShouldThrowEntityNotFoundException() {
        String name = "NonExistent";
        when(departmentRepository.findByDepartmentName(name)).thenReturn(Optional.empty());
        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> departmentService.findByDepartmentName(name)
        );
        assertTrue(ex.getMessage().contains("Department with Name " + name + " not found"));
        verify(departmentRepository).findByDepartmentName(name);
        verifyNoMoreInteractions(departmentRepository);
    }

    @Test
    void createDepartment_ShouldReturnSavedDepartment() {
        Department saved = Department.builder()
                .id(2L)
                .departmentName(inputDepartment.getDepartmentName())
                .departmentDescription(inputDepartment.getDepartmentDescription())
                .build();
        when(departmentRepository.save(any(Department.class))).thenReturn(saved);
        Department result = departmentService.createDepartment(inputDepartment);
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Computer Science", result.getDepartmentName());
        verify(departmentRepository).save(any(Department.class));
        verifyNoMoreInteractions(departmentRepository);
    }

    @Test
    void createDepartment_WhenRepositoryThrowsDataException_ShouldPropagateException() {
        when(departmentRepository.save(any(Department.class)))
                .thenThrow(new DataIntegrityViolationException("Constraint violation"));
        DataIntegrityViolationException ex = assertThrows(
                DataIntegrityViolationException.class,
                () -> departmentService.createDepartment(inputDepartment)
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
        Department result = departmentService.updateDepartment(id, updatedData);
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("NewName", result.getDepartmentName());
        assertEquals("NewDesc", result.getDepartmentDescription());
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
