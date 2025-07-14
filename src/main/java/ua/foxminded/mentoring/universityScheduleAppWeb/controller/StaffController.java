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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StaffService;

import java.util.Set;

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


    @GetMapping("/staff/course/edit-description")
    @PreAuthorize("hasRole('STAFF')")
    public String showUpdateFormCourse(@RequestParam("courseId") Long courseId, Model model, Pageable pageable){
        model.addAttribute("courseUpdateDto", staffService.findCourseByIdUpdate(courseId));
        model.addAttribute("departments", staffService.findAllDepartments(pageable));
        model.addAttribute("teachers", staffService.findAllTeachers(pageable));
        return "staff/course/edit-description";
    }

    @PostMapping("/staff/course/edit-description")
    @PreAuthorize("hasAnyRole('STAFF')")
    public String updateCourse(@RequestParam("courseId") Long courseId,
                               @ModelAttribute("courseUpdateDto") CourseUpdateDto dto){
        staffService.updateCourseById(courseId, dto);
         return "redirect:/staff/staff-home";
    }

    @GetMapping("/staff/course/edit-teachers")
    @PreAuthorize("hasRole('STAFF')")
    public String showUpdateTeachersInCourse(@RequestParam("courseId") Long courseId,
                                             Model model, Pageable pageable){
        model.addAttribute("courseId", courseId);
        model.addAttribute("teacherInstructorIds", staffService.findCourseByIdUpdate(courseId).teacherInstructorId());
        model.addAttribute("teachers", staffService.findAllTeachers(pageable));
        return "staff/course/edit-teachers";
    }

    @PostMapping("/staff/course/edit-teachers")
    @PreAuthorize("hasRole('STAFF')")
    public String updateTeacherInCourse(@RequestParam("courseId") Long courseId,
                                        @RequestParam(value = "teacherInstructorIds", required = false) Set<Long> teacherInstructorIds){
        staffService.updateTeachersInCourse(courseId, teacherInstructorIds);
        return "redirect:/staff/staff-home";
    }




    @GetMapping("/staff/edit/assign-student-to-course/{id}")
    public String showAssignStudent(@PathVariable("id") Long id, Model model){
        model.addAttribute("courseId", id);
        return "staff/edit/assign-student-to-course";
    }


    @GetMapping("/staff/edit/remove-student-from-course/{id}")
    public String showReassignStudent(@PathVariable("id") Long id, Model model){
        model.addAttribute("courseId", id);
        return "staff/edit/remove-student-from-course";
    }

    @PostMapping("/staff/edit/assign-student-to-course/{id}")
    public String assignStudent(@PathVariable("id") Long courseId,
                                @RequestParam("studentId") Long studentId){
        staffService.addStudentToCourse(studentId, courseId);
        return "redirect:/staff/staff-home";
    }

    @PostMapping("/staff/edit/remove-student-from-course/{id}")
    public String reassignStudent(@PathVariable("id") Long courseId,
                                  @RequestParam("studentId") Long studentId){
        staffService.removeStudentFromCourse(studentId, courseId);
        return "redirect:/staff/staff-home";
    }


}
