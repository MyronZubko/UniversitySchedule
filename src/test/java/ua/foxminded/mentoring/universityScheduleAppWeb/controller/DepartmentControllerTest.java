package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentViewDto;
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


@WebMvcTest(DepartmentController.class)
public class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartmentService departmentService;


    @Test
    void listDepartments_ShouldReturnViewWithModelAttributes() throws Exception{

        DepartmentViewDto dto = DepartmentTestDataFactory.createRandomDepartmentViewDto();
        PageImpl<DepartmentViewDto> page = new PageImpl<>(List.of(dto));

        when(departmentService.findAllDepartmentDtos(any(Pageable.class))).thenReturn(page);


        mockMvc.perform(get("/departments"))
                .andExpect(status().isOk())
                .andExpect(view().name("departments"))
                .andExpect(model().attributeExists("departments", "page"))
                .andExpect(model().attribute("departments", contains(dto)));

        verify(departmentService).findAllDepartmentDtos(any(Pageable.class));

    }

}
