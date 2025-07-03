package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    @GetMapping("/staff/edit/assign-student-to-course/{id}")
    public String showAssignStudent(@PathVariable("id") Long id, Model model){
        model.addAttribute("courseId", id);
        return "staff/edit/assign-student-to-course";
    }


    @GetMapping("/staff/edit/reassign-student-from-course/{id}")
    public String showReassignStudent(@PathVariable("id") Long id, Model model){
        model.addAttribute("courseId", id);
        return "staff/edit/reassign-student-from-course";
    }

    @PostMapping("/staff/edit/assign-student-to-course/{id}")
    public String assignStudent(@PathVariable("id") Long courseId,
                                @RequestParam("studentId") Long studentId){
        staffService.addStudentToCourse(studentId, courseId);
        return "redirect:/staff/staff-home";
    }

    @PostMapping("/staff/edit/reassign-student-from-course/{id}")
    public String reassignStudent(@PathVariable("id") Long courseId,
                                  @RequestParam("studentId") Long studentId){
        staffService.removeStudentFromCourse(studentId, courseId);
        return "redirect:/staff/staff-home";
    }


}
