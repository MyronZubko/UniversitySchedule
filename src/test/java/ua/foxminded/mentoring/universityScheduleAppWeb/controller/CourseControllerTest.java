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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.CourseService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.CourseTestDataFactory;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@ExtendWith(SpringExtension.class)
@WebMvcTest(CourseController.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseService courseService;

    @MockitoBean
    private CourseMapper courseMapper;

    private Course course;
    private CourseDto dto;
    private Page<Course> coursePage;

    @BeforeEach
    void setUp() {
        course = CourseTestDataFactory.createDefaultCourse();
        course.setId(7L);

        dto = CourseDto.builder()
                .id(7L)
                .courseName(course.getCourseName())
                .courseDescription(course.getCourseDescription())
                .build();

        coursePage = new PageImpl<>(List.of(course));

        when(courseService.findAll(any(Pageable.class))).thenReturn(coursePage);
        when(courseMapper.toDto(course)).thenReturn(dto);
    }

    @Test
    void listCourses_ShouldReturnViewWithModelAttributes() throws Exception {
        mockMvc.perform(get("/courses"))
                .andExpect(status().isOk())
                .andExpect(view().name("courses"))
                .andExpect(model().attributeExists("courses", "page"))
                .andExpect(model().attribute("courses", contains(dto)));

        verify(courseService).findAll(any(Pageable.class));
        verify(courseMapper).toDto(course);
    }
}
