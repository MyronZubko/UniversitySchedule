package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseFormDto;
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


    @GetMapping("/staff/create/create-course")
    @PreAuthorize("hasRole('STAFF')")
    public String showCreateCourseForm(Model model, Pageable pageable) {
        model.addAttribute("courseFormDto", new CourseFormDto.Builder().build());
        model.addAttribute("departmentsPage",
                staffService.findAllDepartments(pageable));
        return "staff/create/create-course";
    }

    @PostMapping("/staff/create/create-course")
    @PreAuthorize("hasRole('STAFF')")
    public String createCourse(@ModelAttribute("courseFormDto") CourseFormDto dto) {
        staffService.registerNewCourse(dto);
        return "redirect:/staff/staff-home";

    }

/*
    @GetMapping("/admin/edit/edit-course/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public String showUpdateFormCourse(@PathVariable("id") Long id, Model model, Pageable pageable){
        model.addAttribute("courseUpdateDto", adminService.findCourseByIdUpdate(id));
        model.addAttribute("departments", adminService.findAllDepartments(pageable));
        model.addAttribute("teachers", adminService.findAllTeachers(pageable));
        return "admin/edit/edit-course";
    }*/
/*
    @PostMapping("/admin/edit/edit-course/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public String updateCourse(@PathVariable("id") Long id, @ModelAttribute("courseUpdateDto") CourseUpdateDto dto){
        adminService.updateCourseById(id, dto);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin){
            return "redirect:/admin/dashboard";
        } else {

            return "redirect:/staff/staff-home";
        }
    }*/
/*
    @PostMapping("/courses/{id}/delete")
    public String deleteCourse(@PathVariable("id") Long id){
        adminService.deleteCourseById(id);
        return "redirect:/courses";
    }

*/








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
