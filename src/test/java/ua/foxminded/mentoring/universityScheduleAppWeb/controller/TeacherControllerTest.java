package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.TeacherMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.*;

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
    private CourseService courseService;
    @MockitoBean
    private GroupService groupService;

    @MockitoBean
    private ScheduleService scheduleService;

    @MockitoBean
    private RoomService roomService;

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

    @Test
    void showTeacherSchedule_ShouldReturnSchedulePageWithData() throws Exception {
        Long teacherId = 1L;

        RoomViewDto roomViewDto = RoomTestDataFactory.createRandomRoomViewDto();
        PageImpl<RoomViewDto> roomViewDtoPage = new PageImpl<>(List.of(roomViewDto));

        GroupViewDto groupViewDto = GroupTestDataFactory.createRandomGroupViewDto();
        PageImpl<GroupViewDto> groupViewDtoPage = new PageImpl<>(List.of(groupViewDto));

        CourseViewDto courseViewDto = CourseTestDataFactory.createRandomCourseViewDto();
        PageImpl<CourseViewDto> courseViewDtoPage = new PageImpl<>(List.of(courseViewDto));

        ScheduleViewDto scheduleViewDto = ScheduleTestDataFactory.createRandomScheduleViewDto();
        PageImpl<ScheduleViewDto> scheduleViewDtoPage = new PageImpl<>(List.of(scheduleViewDto));


        when(roomService.findAllRoomDtos(any(Pageable.class))).thenReturn(roomViewDtoPage);
        when(groupService.findAllGroupDtos(any(Pageable.class))).thenReturn(groupViewDtoPage);
        when(courseService.findAllCoursesDtos(any(Pageable.class))).thenReturn(courseViewDtoPage);
        when(scheduleService.findAllScheduleViewDtosForTeacherByFilter(
                Mockito.eq(teacherId), any(ScheduleFilterForTeacher.class), any(Pageable.class)))
                .thenReturn(scheduleViewDtoPage);


        mockMvc.perform(get("/teacher/schedule")
                        .param("teacherId", teacherId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher/schedule"))
                .andExpect(model().attributeExists("teacherId"))
                .andExpect(model().attribute("rooms", roomViewDtoPage))
                .andExpect(model().attribute("groups", groupViewDtoPage))
                .andExpect(model().attribute("courses", courseViewDtoPage))
                .andExpect(model().attribute("grouped", scheduleViewDtoPage));


        verify(roomService).findAllRoomDtos(any(Pageable.class));
        verify(groupService).findAllGroupDtos(any(Pageable.class));
        verify(courseService).findAllCoursesDtos(any(Pageable.class));
        verify(scheduleService).findAllScheduleViewDtosForTeacherByFilter(
                Mockito.eq(teacherId), any(ScheduleFilterForTeacher.class), any(Pageable.class));
    }

}
