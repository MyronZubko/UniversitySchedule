package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.DepartmentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.DepartmentService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.DepartmentTestDataFactory;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(DepartmentController.class)
public class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartmentService departmentService;

    @MockitoBean
    private DepartmentMapper departmentMapper;

    private Department department;
    private DepartmentDto dto;
    private Page<Department> departmentsPage;

    @BeforeEach
     void setUp() {
        department = DepartmentTestDataFactory.createDefaultDepartment();
        department.setId(7L);

        dto = DepartmentDto.builder()
                .id(7L)
                .departmentName(department.getDepartmentName())
                .departmentDescription(department.getDepartmentDescription())
                .build();

        departmentsPage = new PageImpl<>(List.of(department));

    }

    @Test
    void listDepartments_ShouldReturnViewWithModelAttributes() throws Exception{

        when(departmentService.findAllDepartment(any(Pageable.class))).thenReturn(departmentsPage);
        when(departmentMapper.toDto(department)).thenReturn(dto);

        mockMvc.perform(get("/departments"))
                .andExpect(status().isOk())
                .andExpect(view().name("departments"))
                .andExpect(model().attributeExists("departments", "page"))
                .andExpect(model().attribute("departments", contains(dto)));

        verify(departmentService).findAllDepartment(any(Pageable.class));
        verify(departmentMapper).toDto(department);
    }

}
