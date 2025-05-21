package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.DepartmentRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class DepartmentServiceTest {

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @BeforeEach
    void setUp() {
        departmentRepository.deleteAll();
    }

    @Test
    void shouldFindByIdSuccessfully() {
        Department dept = new Department();
        dept.setDepartmentName("Mathematics");
        dept.setDepartmentDescription("Math Dept");
        Department saved = departmentRepository.save(dept);

        Department found = departmentService.findById(saved.getId());
        assertEquals("Mathematics", found.getDepartmentName());
        assertEquals("Math Dept", found.getDepartmentDescription());
    }

    @Test
    void findByIdNotFoundShouldThrow() {
        assertThrows(EntityNotFoundException.class, () ->
                departmentService.findById(999L)
        );
    }

    @Test
    void shouldFindByNameSuccessfully() {
        Department dept = new Department();
        dept.setDepartmentName("Physics");
        dept.setDepartmentDescription("Physics Dept");
        departmentRepository.save(dept);

        Department found = departmentService.findByDepartmentName("Physics");
        assertEquals("Physics", found.getDepartmentName());
    }

    @Test
    void findByNameNotFoundShouldThrow() {
        assertThrows(EntityNotFoundException.class, () ->
                departmentService.findByDepartmentName("Chemistry")
        );
    }




    @Test
    void shouldCreateDepartmentSuccessfully() {
        Department dept = new Department();
        dept.setDepartmentName("Philosophy");
        dept.setDepartmentDescription("Philosophy Dept");

        Department created = departmentService.createDepartment(dept);
        assertNotNull(created.getId());
        assertEquals("Philosophy", created.getDepartmentName());
    }

    @Test
    void createDepartmentWithoutNameShouldThrow() {
        Department dept = new Department();

        assertThrows(DataIntegrityViolationException.class, () ->
                departmentService.createDepartment(dept)
        );
    }

    @Test
    void shouldUpdateDepartmentSuccessfully() {
        Department dept = new Department();
        dept.setDepartmentName("Old Dept");
        dept.setDepartmentDescription("Old Desc");
        Department saved = departmentRepository.save(dept);

        Department update = new Department();
        update.setDepartmentName("New Dept");
        update.setDepartmentDescription("New Desc");

        Department updated = departmentService.updateDepartment(saved.getId(), update);
        assertEquals("New Dept", updated.getDepartmentName());
        assertEquals("New Desc", updated.getDepartmentDescription());
    }

    @Test
    void updateDepartmentNotFoundShouldThrow() {
        Department update = new Department();
        update.setDepartmentName("X");
        update.setDepartmentDescription("Y");

        assertThrows(EntityNotFoundException.class, () ->
                departmentService.updateDepartment(888L, update)
        );
    }


    @Test
    void deleteDepartmentNotFoundShouldThrow() {
        assertThrows(IllegalArgumentException.class, () ->
                departmentService.deleteDepartment(777L)
        );
    }
}
