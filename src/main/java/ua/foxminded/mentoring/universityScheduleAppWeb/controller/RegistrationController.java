package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentRegistrationDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StudentService;

@Controller
public class RegistrationController {

    private final StudentService studentService;

    public RegistrationController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/registration")
    public String showRegistrationForm(Model model) {
        model.addAttribute("studentRegistrationDto", new StudentRegistrationDto.Builder().build());
        return "registration";
    }

    @PostMapping("/registration")
    public String registryStudent(@ModelAttribute("studentRegistrationDto") StudentRegistrationDto dto) {
        studentService.registryStudent(dto);
        return "redirect:/login";
    }


}
