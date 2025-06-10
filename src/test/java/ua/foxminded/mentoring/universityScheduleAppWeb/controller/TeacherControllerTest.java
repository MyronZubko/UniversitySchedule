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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.StudentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.TeacherMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StudentService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.TeacherService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.StudentTestDataFactory;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.TeacherTestDataFactory;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TeacherController.class)
public class TeacherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TeacherService teacherService;

    @MockitoBean
    private TeacherMapper teacherMapper;

    private Teacher teacher;
    private TeacherDto dto;
    private Page<Teacher> teachersPage;

    @BeforeEach
    void setUp() {
        teacher = TeacherTestDataFactory.createDefaultTeacher();
        teacher.setId(1L);

        dto = TeacherDto.builder()
                .id(teacher.getId())
                .firstName(teacher.getFirstName())
                .lastName(teacher.getLastName())
                .departmentName(teacher.getDepartment().getDepartmentName())
                .build();

        teachersPage = new PageImpl<>(List.of(teacher));
    }

    @Test
    void listStudents_ShouldReturnViewWithModelAttributes() throws Exception {
        when(teacherService.findAllTeacher(any(Pageable.class))).thenReturn(teachersPage);
        when(teacherMapper.toDto(teacher)).thenReturn(dto);

        mockMvc.perform(get("/teachers"))
                .andExpect(status().isOk())
                .andExpect(view().name("teachers"))
                .andExpect(model().attributeExists("teachers", "page"))
                .andExpect(model().attribute("teachers", contains(dto)));

        verify(teacherService).findAllTeacher(any(Pageable.class));
        verify(teacherMapper).toDto(teacher);
    }
}
