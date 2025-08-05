package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.TeacherMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.TeacherService;

@Controller
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;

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
    public String teacherHome() {
        return "teacher/";
    }
}
