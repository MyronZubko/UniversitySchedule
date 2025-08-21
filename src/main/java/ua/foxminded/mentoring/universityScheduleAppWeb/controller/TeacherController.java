package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.TeacherMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.security.UserPrincipal;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.ScheduleService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.TeacherService;

@Controller
public class TeacherController {

    private final TeacherService teacherService;
    private final ScheduleService scheduleService;

    public TeacherController(TeacherService teacherService,
                             ScheduleService scheduleService) {
        this.teacherService = teacherService;
        this.scheduleService = scheduleService;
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
    public String showTeacherSchedule(@RequestParam("teacherId") Long teacherId, Pageable pageable, Model model) {
        return "teacher/schedule";
    }
}
