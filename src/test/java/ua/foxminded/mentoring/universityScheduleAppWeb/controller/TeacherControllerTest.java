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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.TeacherMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.TeacherService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.CourseTestDataFactory;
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

    @Test
    void listStudents_ShouldReturnViewWithModelAttributes() throws Exception {
        TeacherViewDto dto = TeacherTestDataFactory.createRandomTeacherViewDto();
        Page<TeacherViewDto> page = new PageImpl<>(List.of(dto));
        when(teacherService.findAllTeachersDto(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/teachers"))
                .andExpect(status().isOk())
                .andExpect(view().name("teachers"))
                .andExpect(model().attributeExists("teachers", "page"))
                .andExpect(model().attribute("teachers", contains(dto)));

        verify(teacherService).findAllTeachersDto(any(Pageable.class));
    }

    @Test
    void showTeacherCourses_ShouldReturnViewWithModelAttributes() throws Exception {
        Long teacherId = 8L;

        CourseViewDto dto = CourseTestDataFactory.createRandomCourseViewDto();
        CourseViewDto dtoTwo = CourseTestDataFactory.createRandomCourseViewDto();
        PageImpl<CourseViewDto> page = new PageImpl<>(List.of(dto, dtoTwo));

        when(teacherService.findAllCourseDtosByTeacherId(any(Long.class), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/teacher/courses")
                .param("teacherId", teacherId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher/courses"))
                .andExpect(model().attributeExists("teacherId", "courses"))
                .andExpect(model().attribute("courses", page));

        verify(teacherService).findAllCourseDtosByTeacherId(any(Long.class),any(Pageable.class));

    }
}
