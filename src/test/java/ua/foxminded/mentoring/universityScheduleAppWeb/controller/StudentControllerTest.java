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
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.StudentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StudentService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.StudentTestDataFactory;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
public class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private StudentMapper studentMapper;

    private Student student;
    private StudentDto dto;
    private Page<Student> studentPage;

    @BeforeEach
    void setUp() {
        student = StudentTestDataFactory.createDefaultStudent();
        student.setId(1L);

        dto = StudentDto.builder()
                .id(student.getId())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .groupName(student.getGroup().getGroupName())
                .build();

        studentPage = new PageImpl<>(List.of(student));
    }

    @Test
    void listStudents_ShouldReturnViewWithModelAttributes() throws Exception {
        when(studentService.findAllStudent(any(Pageable.class))).thenReturn(studentPage);
        when(studentMapper.toDto(student)).thenReturn(dto);

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(view().name("students"))
                .andExpect(model().attributeExists("students", "page"))
                .andExpect(model().attribute("students", contains(dto)));

        verify(studentService).findAllStudent(any(Pageable.class));
        verify(studentMapper).toDto(student);
    }
}
