package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.StudentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.security.CustomUserDetailsService;
import ua.foxminded.mentoring.universityScheduleAppWeb.security.UserPrincipal;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StudentService;

@Controller
public class StudentController {
    private final StudentService studentService;
    private final StudentMapper studentMapper;

    public StudentController(StudentService studentService, StudentMapper studentMapper) {
        this.studentService = studentService;
        this.studentMapper = studentMapper;
    }

    @GetMapping("/students")
    public String listStudents(
            @PageableDefault(size = 10, sort = "lastName") Pageable pageable,
            Model model) {

        Page<StudentViewDto> page = studentService.findAllStudentsViewDto(pageable);

        model.addAttribute("students", page.getContent());
        model.addAttribute("page", page);
        return "students";
    }

    @GetMapping("/student/student-page")
    public String studentHome(@AuthenticationPrincipal UserPrincipal principal,
                              Model model){
       model.addAttribute("student", studentService.findStudentViewById(principal.getId()));
        return "student/student-page";
    }

    @GetMapping("/student/courses")
    public String showStudentCourses(@RequestParam("studentId") Long studentId, Pageable pageable, Model model){
        Page<CourseViewDto> page = studentService.findAllCoursesByStudentId(studentId, pageable);
        model.addAttribute("studentId", studentId);
        model.addAttribute("courses", page);

        return "student/courses";

    }

    @GetMapping("/student/schedule")
    public String showStudentSchedule(@RequestParam("studentId") Long studentId, Pageable pageable, Model model){
        return "student/schedule";
    }

}



