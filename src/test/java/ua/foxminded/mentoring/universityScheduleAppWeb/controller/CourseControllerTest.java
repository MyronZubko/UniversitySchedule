package ua.foxminded.mentoring.universityScheduleAppWeb.controller;


import jakarta.persistence.EntityNotFoundException;
import org.hamcrest.Matchers;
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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.AdminService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.CourseService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StudentService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.CourseTestDataFactory;

import java.util.List;
import java.util.Set;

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
    private StudentService studentService;


    @Test
    void listCourses_ShouldReturnViewWithModelAttributes() throws Exception {
        Course course = CourseTestDataFactory.createDefaultCourse();
        course.setId(7L);
        CourseViewDto dto = new CourseViewDto(
                7L,
                course.getCourseName(),
                course.getCourseDescription()
        );
        Page<Course> coursePage = new PageImpl<>(List.of(course));

        Page<CourseViewDto> dtoPage = new PageImpl<>(List.of(dto));
        when(courseService.findAllCoursesDtos(any(Pageable.class))).thenReturn(dtoPage);

        mockMvc.perform(get("/courses"))
                .andExpect(status().isOk())
                .andExpect(view().name("courses"))
                .andExpect(model().attributeExists("courses", "page"))
                .andExpect(model().attribute("courses", contains(dto)));

        verify(courseService).findAllCoursesDtos(any(Pageable.class));
    }

    @Test
    void viewCourse_ShouldReturnViewWithModelAttribute() throws Exception{

         TeacherViewDto teacherDto = new TeacherViewDto(
                1L,
                "Igor",
                "Lytvyn",
                "Grifindor"
        );

         CourseFormDto dto =  CourseFormDto.builder()
                        .id(1L)
                        .courseName("Math")
                        .courseDescription("Math description")
                        .departmentId(3L)
                        .teacherInstructor(Set.of(teacherDto))
                        .build();

        when(courseService.findCourseFormDtoById(any(Long.class))).thenReturn(dto);
        mockMvc.perform(get("/course/page").param("courseId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("course/page"))
                .andExpect(model().attributeExists("course"))
                .andExpect(model().attribute("course", dto));

        verify(courseService).findCourseFormDtoById(any(Long.class));

    }

    @Test
    void whenEntityNotFound_ShouldReturns404() throws Exception {
        Long id = 952L;
        when(courseService.findCourseFormDtoById(id))
                .thenThrow(new EntityNotFoundException("Course with id " + id + " not found"));

        mockMvc.perform(get("/course/page").param("courseId", id.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/courses"))
                .andExpect(flash().attribute("error", "Course with id " + id + " not found"));
    }


    @Test
    void whenExceptionThrow_ShouldReturnsErrorPageWithAttributes() throws Exception{
        mockMvc.perform(get("/test-exception"))
                .andExpect(status().isOk())
                .andExpect(view().name("error-page"))
                .andExpect(model().attributeExists("error"))
                .andExpect(model().attribute("error", Matchers.hasProperty("status", Matchers.is(500))))
                .andExpect(model().attribute("error", Matchers.hasProperty("message", Matchers.is("Internal Server Error"))))
                .andExpect(model().attribute("error", Matchers.hasProperty("exception", Matchers.is("Test exception occurred"))));
    }

}
