package ua.foxminded.mentoring.universityScheduleAppWeb.controller;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StaffService;

import java.util.Set;

@Controller
@RequestMapping("/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping("/home")
    public String showStaffHome(@PageableDefault(size = 10, sort = "timestamp")
                                Pageable pageable, Model model) {
        Page<AuditDto> logsPage = staffService.getHistory(pageable);
        model.addAttribute("logsPage", logsPage);
        return "staff/home";
    }


    @GetMapping("/course/create")
    @PreAuthorize("hasRole('STAFF')")
    public String showCreateCourseForm(Model model, Pageable pageable) {
        model.addAttribute("courseFormDto", new CourseFormDto.Builder().build());
        model.addAttribute("departmentsPage",
                staffService.findAllDepartmentDtos(pageable));
        return "staff/course/create";
    }

    @PostMapping("/course/create")
    @PreAuthorize("hasRole('STAFF')")
    public String createCourse(@ModelAttribute("courseFormDto") CourseFormDto dto) {
        staffService.createNewCourse(dto);
        return "redirect:/staff/home";

    }

    @GetMapping("/course/edit-description")
    @PreAuthorize("hasRole('STAFF')")
    public String showUpdateFormCourse(@RequestParam("courseId") Long courseId, Model model, Pageable pageable) {
        model.addAttribute("courseUpdateDto", staffService.findCourseUpdateDtoById(courseId));
        model.addAttribute("departments", staffService.findAllDepartmentDtos(pageable));
        model.addAttribute("teachers", staffService.findAllTeacherDtos(pageable));
        return "staff/course/edit-description";
    }

    @PostMapping("/course/edit-description")
    @PreAuthorize("hasAnyRole('STAFF')")
    public String updateCourse(@RequestParam("courseId") Long courseId,
                               @ModelAttribute("courseUpdateDto") CourseUpdateDto dto) {
        staffService.updateCourseById(courseId, dto);
        return "redirect:/staff/home";
    }

    @GetMapping("/course/edit-teachers")
    @PreAuthorize("hasRole('STAFF')")
    public String showUpdateTeachersInCourse(@RequestParam("courseId") Long courseId,
                                             Model model, Pageable pageable) {
        model.addAttribute("courseId", courseId);
        model.addAttribute("teacherInstructorIds",
                staffService.findCourseUpdateDtoById(courseId).teacherInstructorId());
        model.addAttribute("teachers", staffService.findAllTeacherDtos(pageable));
        return "staff/course/edit-teachers";
    }

    @PostMapping("/course/edit-teachers")
    @PreAuthorize("hasRole('STAFF')")
    public String updateTeacherInCourse(@RequestParam("courseId") Long courseId,
                                        @RequestParam(value = "teacherInstructorIds", required = false) Set<Long> teacherInstructorIds) {
        staffService.updateTeachersInCourse(courseId, teacherInstructorIds);
        return "redirect:/staff/home";
    }

    @GetMapping("/course/assign-student-to-course/{id}")
    public String showAssignStudent(@PathVariable("id") Long id, Model model) {
        model.addAttribute("courseId", id);
        return "staff/course/assign-student-to-course";
    }


    @GetMapping("/course/remove-student-from-course/{id}")
    public String showReassignStudent(@PathVariable("id") Long id, Model model) {
        model.addAttribute("courseId", id);
        return "staff/course/remove-student-from-course";
    }

    @PostMapping("/course/assign-student-to-course/{id}")
    public String assignStudent(@PathVariable("id") Long courseId,
                                @RequestParam("studentId") Long studentId) {
        staffService.addStudentToCourse(studentId, courseId);
        return "redirect:/staff/home";
    }

    @PostMapping("/course/remove-student-from-course/{id}")
    public String removeStudent(@PathVariable("id") Long courseId,
                                @RequestParam("studentId") Long studentId) {
        staffService.removeStudentFromCourse(studentId, courseId);
        return "redirect:/staff/home";
    }

    @GetMapping("/group/create")
    public String showCreateGroupForm(Model model, Pageable pageable) {
        model.addAttribute("groupFormDto", new GroupFormDto.Builder().build());
        model.addAttribute("departmentsPage",
                staffService.findAllDepartmentDtos(pageable));
        model.addAttribute("teachersPage",
                staffService.findAllTeacherDtosWithoutGroup(pageable));
        return "staff/group/create";
    }

    @PostMapping("/group/create")
    public String createGroup(@ModelAttribute("groupFormDto") GroupFormDto dto) {
        staffService.createNewGroup(dto);
        return "redirect:/home";
    }

    @GetMapping("/group/add-student-to-group")
    public String showAddStudentToGroup(@RequestParam("groupId") Long groupId, Model model) {
        model.addAttribute("groupId", groupId);
        return "staff/group/add-student-to-group";
    }

    @PostMapping("/group/add-student-to-group")
    public String addStudentToGroup(@RequestParam("groupId") Long groupId,
                                    @RequestParam("studentId") Long studentId) {
        staffService.addStudentToGroup(studentId, groupId);
        return "redirect:/staff/home";
    }

    @GetMapping("/group/remove-student-from-group")
    public String showRemoveStudentFromGroup(@RequestParam("groupId") Long groupId, Model model) {
        model.addAttribute("groupId", groupId);
        return "staff/group/remove-student-from-group";
    }

    @PostMapping("/group/remove-student-from-group")
    public String removeStudentFromGroup(@RequestParam("studentId") Long studentId) {
        staffService.removeStudentFromCourse(studentId);
        return "redirect:/staff/home";
    }

    @GetMapping("/group/change-academic-advisor")
    public String showChangeAcademicAdvisor(@RequestParam("groupId") Long groupId,
                                            Model model, Pageable pageable) {
        model.addAttribute("groupId", groupId);
        model.addAttribute("teachers", staffService.findAllTeacherDtosWithoutGroup(pageable).getContent());
        return "staff/group/change-academic-advisor";
    }

    @PostMapping("/group/change-academic-advisor")
    public String changeAcademicAdvisor(@RequestParam("groupId") Long groupId,
                                        @RequestParam("teacherId") Long teacherId) {
        staffService.changeAcademicAdvisor(groupId, teacherId);
        return "redirect:/staff/home";
    }

    @GetMapping("/group/edit-description")
    public String showEditGroupDescription(@RequestParam("groupId") Long groupId,
                                           Model model, Pageable pageable) {

        model.addAttribute("groupId", groupId);
        model.addAttribute("groupUpdateDto", staffService.findGroupUpdateDtoById(groupId));
        model.addAttribute("departments", staffService.findAllDepartmentDtos(pageable));
        return "staff/group/edit-description";
    }

    @PostMapping("/group/edit-description")
    public String editGroupDescription(@RequestParam("groupId") Long groupId,
                                       @ModelAttribute("groupUpdateDto") GroupUpdateDto dto) {

        staffService.updateGroupDescription(groupId, dto);

        return "redirect:/staff/staff-home";
    }


    @GetMapping("/student/description")
    public String showStudentDescription(@RequestParam("studentId") Long studentId,
                                         Model model){
        StudentViewDto student = staffService.findStudentViewDtoById(studentId);
        model.addAttribute("student", student);
        return "staff/student/description";

    }

    @GetMapping("/student/courses")
    public String showStudentCourses(@RequestParam("studentId") Long studentId, Pageable pageable, Model model) {

        Page<CourseViewDto> page = staffService.findAllCourseDtosByStudentId(studentId, pageable);

        model.addAttribute("studentId", studentId);
        model.addAttribute("courses", page);

        return "student/courses";

    }

    @GetMapping("/student/edit-description")
    public String showEditStudentDescription(@RequestParam("studentId") Long studentId, Model model,
                                             Pageable pageable){

        StudentUpdateDto dto = staffService.findStudentUpdateDto(studentId);
        Page<GroupViewDto> groups = staffService.findAllGroupDtos(pageable);
        model.addAttribute("studentId", studentId);
        model.addAttribute("studentUpdateDto", dto);
        model.addAttribute("groups", groups);

        return "staff/student/edit-description";
    }

    @PostMapping("/student/edit-description")
    public String editStudentDescription(@RequestParam("studentId") Long studentId,
                                         @ModelAttribute("studentUpdateDto") StudentUpdateDto dto){
        staffService.updateStudentDescription(studentId,dto);
        return "redirect:/staff/home";
    }



}
