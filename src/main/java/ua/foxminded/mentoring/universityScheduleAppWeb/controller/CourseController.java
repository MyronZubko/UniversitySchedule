package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.CourseService;

@Controller
public class CourseController {
    private final CourseService courseService;
    private final CourseMapper courseMapper;

    public CourseController(CourseService courseService, CourseMapper courseMapper) {
        this.courseService = courseService;
        this.courseMapper = courseMapper;
    }

    @GetMapping("/courses")
    public String listCourses(
            @PageableDefault(size = 10, sort = "id") Pageable pageable,
            Model model) {
        Page<CourseViewDto> page = courseService.findAll(pageable)
                .map(courseMapper::toDto);

        model.addAttribute("courses", page.getContent());
        model.addAttribute("page", page);
        return "courses";
    }
}
