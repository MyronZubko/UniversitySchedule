package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.RoomService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.ScheduleService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StudentService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.TeacherService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.*;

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
    private TeacherService teacherService;

    @MockitoBean
    private ScheduleService scheduleService;

    @MockitoBean
    private RoomService roomService;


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
    @Test
    void showStudentSchedule_ShouldReturnSchedulePageWithData() throws Exception {
        Long studentId = 1L;


        RoomViewDto roomViewDto = RoomTestDataFactory.createRandomRoomViewDto();
        PageImpl<RoomViewDto> roomViewDtoPage = new PageImpl<>(List.of(roomViewDto));

        TeacherViewDto teacherViewDto = TeacherTestDataFactory.createRandomTeacherViewDto();
        PageImpl<TeacherViewDto> teacherViewDtoPage = new PageImpl<>(List.of(teacherViewDto));

        CourseViewDto courseViewDto = CourseTestDataFactory.createRandomCourseViewDto();
        PageImpl<CourseViewDto> courseViewDtoPage = new PageImpl<>(List.of(courseViewDto));

        ScheduleViewDto scheduleViewDto = ScheduleTestDataFactory.createRandomScheduleViewDto();
        PageImpl<ScheduleViewDto> scheduleViewDtoPage = new PageImpl<>(List.of(scheduleViewDto));

        when(roomService.findAllRoomDtos(any(Pageable.class))).thenReturn(roomViewDtoPage);
        when(teacherService.findAllTeachersDto(any(Pageable.class))).thenReturn(teacherViewDtoPage);
        when(studentService.findAllCourseDtosByStudentId(Mockito.eq(studentId), any(Pageable.class)))
                .thenReturn(courseViewDtoPage);
        when(scheduleService.findAllScheduleViewDtosForStudentByFilter(any(ScheduleFilterForStudent.class)
                , any(Pageable.class))).thenReturn(scheduleViewDtoPage);

        mockMvc.perform(get("/student/schedule")
                        .param("studentId", studentId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("student/schedule"))
                .andExpect(model().attributeExists("studentId"))
                .andExpect(model().attribute("rooms", roomViewDtoPage))
                .andExpect(model().attribute("teachers", teacherViewDtoPage))
                .andExpect(model().attribute("courses", courseViewDtoPage))
                .andExpect(model().attribute("grouped", scheduleViewDtoPage));

        verify(roomService).findAllRoomDtos(any(Pageable.class));
        verify(teacherService).findAllTeachersDto(any(Pageable.class));
        verify(studentService).findAllCourseDtosByStudentId(Mockito.eq(studentId), any(Pageable.class));
        verify(scheduleService).findAllScheduleViewDtosForStudentByFilter(any(), any(Pageable.class));
    }

}
