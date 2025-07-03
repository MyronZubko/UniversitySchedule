package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StaffService;
@Controller
public class StaffController {
    
    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping("/staff/staff-home")
    public String showStaffHome(@PageableDefault(size = 10, sort = "timestamp")
                                Pageable pageable, Model model){
        Page<AuditDto> logsPage =  staffService.getHistory(pageable);
        model.addAttribute("logsPage", logsPage);
        return "staff/staff-home";
    }
}
