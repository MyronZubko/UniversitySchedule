package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.StudentMapper;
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

        Page<StudentViewDto> page = studentService.findAllStudent(pageable)
                .map(studentMapper::toDto);

        model.addAttribute("students", page.getContent());
        model.addAttribute("page", page);
        return "students";
    }

    @GetMapping("/student/student-home")
    public String studentHome(){
        return "student/student-home";
    }
}
