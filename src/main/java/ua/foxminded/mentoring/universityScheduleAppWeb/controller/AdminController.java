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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherCreationDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.*;

@Controller
public class AdminController {
    private final AuditLogService auditLogService;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final GroupService groupService;
    private final DepartmentService departmentService;

    public AdminController(AuditLogService auditLogService,
                           StudentService studentService,
                           GroupService groupService,
                           DepartmentService departmentService,
                           TeacherService teacherService) {
        this.auditLogService = auditLogService;
        this.studentService = studentService;
        this.groupService = groupService;
        this.departmentService = departmentService;
        this.teacherService = teacherService;
    }

    @GetMapping("/admin/dashboard")
    public String getDashboard(
            @PageableDefault(size = 10, sort = "timestamp") Pageable pageable,
            Model model) {

        Page<AuditDto> logsPage = auditLogService.getHistory(pageable);
        model.addAttribute("logsPage", logsPage);

        return "admin/dashboard";
    }

    @GetMapping("/admin/create/create-student")
    public String showCreateStudentForm(Model model) {
        model.addAttribute("studentDto", new StudentCreationDto("", "", null,
                "", ""));
        model.addAttribute("groups", groupService.findAllGroups());
        return "admin/create/create-student";
    }

    @PostMapping("/admin/create/create-student")
    public String createStudent(@ModelAttribute("studentDto") StudentCreationDto dto) {
        Student student = studentService.registerStudent(dto);
        studentService.createStudent(student);
        return "redirect:/create/dashboard";
    }

    @GetMapping("/admin/create/create-teacher")
    public String showCreateTeacherForm(Model model){
        model.addAttribute("teacherCreationDto", new TeacherCreationDto("","",
                null,"",""));
        model.addAttribute("departments", departmentService.findAllDepartmentAsList());
        return "admin/create/create-teacher";
    }

    @PostMapping("/admin/create/create-teacher")
    public  String createTeacher(@ModelAttribute("teacherCreationDto") TeacherCreationDto dto){
        Teacher teacher = teacherService.registerTeacher(dto);
        teacherService.createTeacher(teacher);
        return "redirect:/admin/dashboard";
    }




}
