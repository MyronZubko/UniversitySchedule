package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.CourseService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StudentService;

@Controller
public class CourseController {
    private final CourseService courseService;
    private final StudentService studentService;

    public CourseController(CourseService courseService, StudentService studentService) {
        this.courseService = courseService;
        this.studentService = studentService;
    }

    @GetMapping("/courses")
    public String listCourses(
            @PageableDefault(size = 10, sort = "id") Pageable pageable,
            Model model) {
        Page<CourseViewDto> page = courseService.findAllCoursesDtos(pageable);
        model.addAttribute("courses", page.getContent());
        model.addAttribute("page", page);
        return "courses";
    }

    @GetMapping("/course/page")
    public String viewCourse(@RequestParam("courseId") Long id, Model model) {
        CourseFormDto dto = courseService.findCourseFormDtoById(id);
        model.addAttribute("course", dto);
        return "course/page";
    }

    @GetMapping("/test-exception")
    public String throwException() {
        throw new RuntimeException("Test exception occurred");
    }


    @GetMapping("/course/students")
    public String showStudentsInCourse(@RequestParam("courseId") Long courseId, Model model, Pageable pageable){

        Page <StudentViewDto> students = studentService.findAllStudentDtosByCourse(courseId, pageable);

        model.addAttribute("courseId", courseId );
        model.addAttribute("students", students);
        model.addAttribute("page", students);
        return "course/students";
    }
}
