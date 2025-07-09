package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.AdminService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.CourseService;

@Controller
public class CourseController {
    private final CourseService courseService;
    private final CourseMapper courseMapper;

    private final AdminService adminService;

    public CourseController(CourseService courseService,
                            CourseMapper courseMapper,
                            AdminService adminService) {
        this.courseService = courseService;
        this.courseMapper = courseMapper;
        this.adminService = adminService;
    }

    @GetMapping("/courses")
    public String listCourses(
            @PageableDefault(size = 10, sort = "id") Pageable pageable,
            Model model) {
        Page<CourseViewDto> page = adminService.
                findAllCourses(pageable);
        model.addAttribute("courses", page.getContent());
        model.addAttribute("page", page);
        return "courses";
    }

    @GetMapping("/course-page/{id}")
    public String viewCourse(@PathVariable("id") Long id, Model model){
        CourseFormDto dto = adminService.findCourseById(id);
        model.addAttribute("course", dto);
        return "course-page";
    }

    @GetMapping("/test-exception")
    public String throwException() {
        throw new RuntimeException("Test exception occurred");
    }
}
