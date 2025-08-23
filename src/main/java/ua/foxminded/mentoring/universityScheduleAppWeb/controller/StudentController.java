package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFilterForStudent;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.StudentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.security.UserPrincipal;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.*;

@Controller
public class StudentController {
    private final StudentService studentService;
    private final ScheduleService scheduleService;
    private final TeacherService teacherService;
    private final CourseService courseService;
    private final RoomService roomService;

    public StudentController(StudentService studentService,
                             ScheduleService scheduleService,
                             RoomService roomService,
                             CourseService courseService,
                             TeacherService teacherService) {
        this.studentService = studentService;
        this.scheduleService = scheduleService;
        this.roomService = roomService;
        this.teacherService = teacherService;
        this.courseService = courseService;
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
                                      @ModelAttribute("filter") ScheduleFilterForStudent filter,
                                      Pageable pageable, Model model) {
        model.addAttribute("filter", new ScheduleFilterForStudent.Builder().build());
        model.addAttribute("studentId", studentId);
        model.addAttribute("rooms", roomService.findAllRoomDtos(pageable));
        model.addAttribute("teachers", teacherService.findAllTeachersDto(pageable));
        model.addAttribute("courses", courseService.findAllCoursesDtos(pageable));

        Page<ScheduleViewDto> grouped = scheduleService.findAllScheduleViewDtosForStudentByFilter(filter, pageable);

        return "student/schedule";

    }

}



