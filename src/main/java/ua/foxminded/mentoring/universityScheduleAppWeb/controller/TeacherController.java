package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFilterForTeacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.security.UserPrincipal;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.CourseService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.GroupService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.ScheduleService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.TeacherService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.RoomService;


@Controller
public class TeacherController {

    private final TeacherService teacherService;
    private final ScheduleService scheduleService;
    private final CourseService courseService;
    private final RoomService roomService;
    private final GroupService groupService;

    public TeacherController(TeacherService teacherService,
                             ScheduleService scheduleService,
                             CourseService courseService,
                             RoomService roomService,
                             GroupService groupService) {
        this.teacherService = teacherService;
        this.scheduleService = scheduleService;
        this.courseService = courseService;
        this.roomService = roomService;
        this.groupService = groupService;
    }

    @GetMapping("/teachers")
    public String listTeachers(
            @PageableDefault(size = 10, sort = "lastName") Pageable pageable,
            Model model) {

        Page<TeacherViewDto> page = teacherService.findAllTeachersDto(pageable);

        model.addAttribute("teachers", page.getContent());
        model.addAttribute("page", page);

        return "teachers";
    }

    @GetMapping("/teacher/home")
    public String teacherHome(@AuthenticationPrincipal UserPrincipal principal,
                              Model model) {
        model.addAttribute("teacher", teacherService.findTeacherViewDtoById(principal.getId()));
        return "teacher/home";
    }

    @GetMapping("/teacher/courses")
    public String showTeacherCourses(@RequestParam("teacherId") Long teacherId, Pageable pageable, Model model) {

        Page<CourseViewDto> page = teacherService.findAllCourseDtosByTeacherId(teacherId, pageable);

        model.addAttribute("teacherId", teacherId);
        model.addAttribute("courses", page);

        return "teacher/courses";
    }
    @GetMapping("/teacher/schedule")
    public String showStudentSchedule(@RequestParam("teacherId") Long teacherId,
                                      @Valid @ModelAttribute("filter") ScheduleFilterForTeacher filter,
                                      BindingResult result,
                                      Pageable pageable, Model model) {

        model.addAttribute("teacherId", teacherId);
        model.addAttribute("rooms", roomService.findAllRoomDtos(pageable));
        model.addAttribute("groups", groupService.findAllGroupDtos(pageable));
        model.addAttribute("courses", courseService.findAllCoursesDtos(pageable));

        if(result.hasErrors()){
            model.addAttribute("errors", result);
            return "teacher/schedule";
        }

        Page<ScheduleViewDto> grouped = scheduleService
                .findAllScheduleViewDtosForTeacherByFilter(teacherId, filter, pageable);
        model.addAttribute("grouped", grouped);

        return "teacher/schedule";

    }
}
