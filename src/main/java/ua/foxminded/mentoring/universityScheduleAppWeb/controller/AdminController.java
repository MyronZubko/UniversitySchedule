package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.AuditLogService;

@Controller
public class AdminController {
    private final AuditLogService auditLogService;

    public AdminController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;

    }

    @GetMapping("/admin/dashboard")
    public String getDashboard(
            @PageableDefault(size = 10, sort = "timestamp") Pageable pageable,
            Model model) {

        Page<AuditDto> logsPage = auditLogService.getHistory(pageable);
        model.addAttribute("logsPage", logsPage);

        return "admin/dashboard";
    }

    @GetMapping({"/admin/student/create-student"})
    public String create() {
        return "admin/student/create-student";
    }





}
