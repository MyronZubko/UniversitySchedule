package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Schedule;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.AdminService;

@Controller
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/admin/dashboard")
    public String getDashboard(
            @PageableDefault(size = 10, sort = "timestamp") Pageable pageable,
            Model model) {
        Page<AuditDto> logsPage = adminService.getHistory(pageable);
        model.addAttribute("logsPage", logsPage);
        return "admin/dashboard";
    }

    @GetMapping("/admin/create/create-student")
    public String showCreateStudentForm(Model model) {
        model.addAttribute("studentDto", new StudentFormDto(null,
                null, null, null, null));
        model.addAttribute("groupsPage",
                adminService.findAllGroups(PageRequest.of(0, 10)));
        return "admin/create/create-student";
    }

    @PostMapping("/admin/create/create-student")
    public String createStudent(@ModelAttribute("studentDto") StudentFormDto dto) {
        Student student = adminService.registerStudent(dto);
        adminService.createStudent(student);
        return "redirect:/create/dashboard";
    }

    @GetMapping("/admin/create/create-teacher")
    public String showCreateTeacherForm(Model model) {
        model.addAttribute("teacherCreationDto", new TeacherFormDto(null,
                null, null, null, null));
        model.addAttribute("departmentsPage",
                adminService.findAllDepartments(PageRequest.of(0, 10)));
        return "admin/create/create-teacher";
    }

    @PostMapping("/admin/create/create-teacher")
    public String createTeacher(@ModelAttribute("teacherCreationDto") TeacherFormDto dto) {
        Teacher teacher = adminService.registerTeacher(dto);
        adminService.createTeacher(teacher);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/create/create-course")
    public String showCreateCourseForm(Model model) {
        model.addAttribute("courseFormDto", new CourseFormDto(null,
                null, null, null, null));
        model.addAttribute("departmentsPage",
                adminService.findAllDepartments(PageRequest.of(0, 10)));
        return "admin/create/create-course";
    }

    @PostMapping("/admin/create/create-course")
    public String createCourse(@ModelAttribute("courseFormDto") CourseFormDto dto) {
        adminService.createCourse(adminService.registerCourse(dto));
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/create/create-department")
    public String showCreateDepartmentForm(Model model) {
        model.addAttribute("departmentFormDto",
                new DepartmentFormDto(null, null));
        return "admin/create/create-department";
    }

    @PostMapping("/admin/create/create-department")
    public String createDepartment(@ModelAttribute("departmentFormDto") DepartmentFormDto dto) {
        adminService.createDepartment(adminService.DepartmentDtoToEntity(dto));
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/create/create-group")
    public String showCreateGroupForm(Model model) {
        model.addAttribute("groupFormDto", new GroupFormDto(null,
                null, null));
        model.addAttribute("departmentsPage",
                adminService.findAllDepartments(PageRequest.of(0, 10)));
        model.addAttribute("teachersPage",
                adminService.findAllTeachers(PageRequest.of(0, 10)));
        return "admin/create/create-group";
    }

    @PostMapping("/admin/create/create-group")
    public String createGroup(@ModelAttribute("groupFormDto") GroupFormDto dto) {
        adminService.createGroup(adminService.registerGroup(dto));
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/create/create-room")
    public String showCreateRoomForm(Model model) {
        model.addAttribute("roomFormDto", new RoomFormDto(null,
                null, null));
        return "admin/create/create-room";
    }

    @PostMapping("/admin/create/create-room")
    public String createRoom(@ModelAttribute("roomFormDto") RoomFormDto dto) {
        adminService.createRoom(adminService.RoomDtoToEntity(dto));
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/create/create-schedule")
    public String showCreateScheduleForm(Model model) {
        model.addAttribute("scheduleFormDto", new ScheduleFormDto(null, null,
                null, null, null, null, null));
        model.addAttribute("groupsPage",
                adminService.findAllGroups(PageRequest.of(0, 10)));
        model.addAttribute("coursesPage",
                adminService.findAllCourses(PageRequest.of(0, 10)));
        model.addAttribute("teachersPage",
                adminService.findAllTeachers(PageRequest.of(0, 10)));
        model.addAttribute("roomsPage",
                adminService.findAllRooms(PageRequest.of(0, 10)));
        return "admin/create/create-schedule";
    }

    @PostMapping("/admin/create/create-schedule")
    public String createSchedule(@ModelAttribute("scheduleFormDto") ScheduleFormDto dto) {
        Schedule schedule = adminService.registerSchedule(dto);
        adminService.createSchedule(schedule);
        return "redirect:/admin/dashboard";
    }
}
