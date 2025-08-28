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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFilterForStudent;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.security.UserPrincipal;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.RoomService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.ScheduleService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StudentService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.TeacherService;

@Controller
public class StudentController {
    private final StudentService studentService;
    private final ScheduleService scheduleService;
    private final TeacherService teacherService;
    private final RoomService roomService;

    public StudentController(StudentService studentService,
                             ScheduleService scheduleService,
                             RoomService roomService,
                             TeacherService teacherService) {
        this.studentService = studentService;
        this.scheduleService = scheduleService;
        this.roomService = roomService;
        this.teacherService = teacherService;

    }

    @GetMapping("/students")
    public String listStudents(
            @PageableDefault(size = 10, sort = "lastName") Pageable pageable,
            Model model) {

        Page<StudentViewDto> page = studentService.findAllStudentDtos(pageable);

        model.addAttribute("students", page.getContent());
        model.addAttribute("page", page);
        return "students";
    }

    @GetMapping("/student/home")
    public String studentHome(@AuthenticationPrincipal UserPrincipal principal,
                              Model model) {

        model.addAttribute("student", studentService.findStudentViewDtoById(principal.getId()));

        return "student/home";
    }

    @GetMapping("/student/courses")
    public String showStudentCourses(@RequestParam("studentId") Long studentId, Pageable pageable, Model model) {

        Page<CourseViewDto> page = studentService.findAllCourseDtosByStudentId(studentId, pageable);

        model.addAttribute("studentId", studentId);
        model.addAttribute("courses", page);

        return "student/courses";

    }

    @GetMapping("/student/schedule")
    public String showStudentSchedule(@RequestParam("studentId") Long studentId,
                                      @Valid @ModelAttribute("filter") ScheduleFilterForStudent filter,
                                      BindingResult result,
                                      Pageable pageable, Model model) {

        model.addAttribute("studentId", studentId);
        model.addAttribute("rooms", roomService.findAllRoomDtos(pageable));
        model.addAttribute("teachers", teacherService.findAllTeachersDto(pageable));
        model.addAttribute("courses", studentService.findAllCourseDtosByStudentId(studentId, pageable));

        if(result.hasErrors()){
            model.addAttribute("errors", result);
            return "student/schedule";
        }

        Page<ScheduleViewDto> grouped = scheduleService
                .findAllScheduleViewDtosForStudentByFilter(filter, pageable);
        model.addAttribute("grouped", grouped);

        return "student/schedule";

    }

}



