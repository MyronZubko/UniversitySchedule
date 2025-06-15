package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentCreationDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.AuditLogService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.GroupService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StudentService;

@Controller
public class AdminController {
    private final AuditLogService auditLogService;
    private final StudentService studentService;
    private final GroupService groupService;

    public AdminController(AuditLogService auditLogService,
                           StudentService studentService,
                           GroupService groupService) {
        this.auditLogService = auditLogService;
        this.studentService = studentService;
        this.groupService = groupService;
    }

    @GetMapping("/admin/dashboard")
    public String getDashboard(
            @PageableDefault(size = 10, sort = "timestamp") Pageable pageable,
            Model model) {

        Page<AuditDto> logsPage = auditLogService.getHistory(pageable);
        model.addAttribute("logsPage", logsPage);

        return "admin/dashboard";
    }

    @GetMapping("/admin/student/create-student")
    public String showCreateForm(Model model) {
        model.addAttribute("studentDto", new StudentCreationDto("", "", null, "", ""));
        model.addAttribute("groups", groupService.findAllGroups());
        return "admin/student/create-student";
    }

    @PostMapping("/admin/student/create-student")
    public String createStudent(@ModelAttribute("studentDto") StudentCreationDto dto) {
        Student student = studentService.registerStudent(dto);
        studentService.createStudent(student);
        return "redirect:/admin/dashboard";
    }




}
