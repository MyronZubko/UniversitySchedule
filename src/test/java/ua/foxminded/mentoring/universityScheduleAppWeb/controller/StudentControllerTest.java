package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StudentService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.CourseTestDataFactory;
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


    @Test
    void listStudents_ShouldReturnViewWithModelAttributes() throws Exception {
        StudentViewDto dto = StudentTestDataFactory.createRandomStudentViewDto();
        PageImpl<StudentViewDto> page = new PageImpl<>(List.of(dto));

        when(studentService.findAllStudentDtos(any(Pageable.class))).thenReturn(page);


        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(view().name("students"))
                .andExpect(model().attributeExists("students", "page"))
                .andExpect(model().attribute("students", contains(dto)));

        verify(studentService).findAllStudentDtos(any(Pageable.class));

    }

    @Test
    void showStudentCourses_ShouldReturnViewWithModelAttributes() throws Exception {
        Long studentId = 5L;

        CourseViewDto dto = CourseTestDataFactory.createRandomCourseViewDto();
        CourseViewDto dtoTwo = CourseTestDataFactory.createRandomCourseViewDto();
        PageImpl<CourseViewDto> page = new PageImpl<>(List.of(dto, dtoTwo));

        when(studentService.findAllCourseDtosByStudentId(any(Long.class), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/student/courses")
                        .param("studentId", studentId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("student/courses"))
                .andExpect(model().attributeExists("studentId", "courses"))
                .andExpect(model().attribute("courses", page));

        verify(studentService).findAllCourseDtosByStudentId(any(Long.class), any(Pageable.class));
    }
}
