package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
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
import ua.foxminded.mentoring.universityScheduleAppWeb.service.*;

@Controller
public class AdminController {
    private final AuditLogService auditLogService;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final GroupService groupService;
    private final DepartmentService departmentService;
    private final CourseService courseService;
    private final RoomService roomService;

    private final ScheduleService scheduleService;

    public AdminController(AuditLogService auditLogService,
                           StudentService studentService,
                           GroupService groupService,
                           DepartmentService departmentService,
                           TeacherService teacherService,
                           CourseService courseService,
                           RoomService roomService,
                           ScheduleService scheduleService) {
        this.auditLogService = auditLogService;
        this.studentService = studentService;
        this.groupService = groupService;
        this.departmentService = departmentService;
        this.teacherService = teacherService;
        this.courseService = courseService;
        this.roomService = roomService;
        this.scheduleService = scheduleService;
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
        model.addAttribute("studentDto", new StudentFormDto("", "", null,
                "", ""));
        model.addAttribute("groups", groupService.findAllGroups());
        return "admin/create/create-student";
    }

    @PostMapping("/admin/create/create-student")
    public String createStudent(@ModelAttribute("studentDto") StudentFormDto dto) {
        Student student = studentService.registerStudent(dto);
        studentService.createStudent(student);
        return "redirect:/create/dashboard";
    }

    @GetMapping("/admin/create/create-teacher")
    public String showCreateTeacherForm(Model model) {
        model.addAttribute("teacherCreationDto", new TeacherFormDto("", "",
                null, "", ""));
        model.addAttribute("departments", departmentService.findAllDepartmentAsList());
        return "admin/create/create-teacher";
    }

    @PostMapping("/admin/create/create-teacher")
    public String createTeacher(@ModelAttribute("teacherCreationDto") TeacherFormDto dto) {
        Teacher teacher = teacherService.registerTeacher(dto);
        teacherService.createTeacher(teacher);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/create/create-course")
    public String showCreateCourseForm(Model model) {
        model.addAttribute("courseFormDto", new CourseFormDto(null, "", "",
                null, null));
        model.addAttribute("departments", departmentService.findAllDepartmentAsList());
        return "admin/create/create-course";
    }

    @PostMapping("/admin/create/create-course")
    public String createCourse(@ModelAttribute("courseFormDto") CourseFormDto dto) {
        courseService.createCourse(courseService.registerCourse(dto));
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/create/create-department")
    public String showCreateDepartmentForm(Model model) {
        model.addAttribute("departmentFormDto", new DepartmentFormDto("", ""));
        return "admin/create/create-department";
    }

    @PostMapping("/admin/create/create-department")
    public String createDepartment(@ModelAttribute("departmentFormDto") DepartmentFormDto dto) {
        departmentService.createDepartment(departmentService.registerDepartment(dto));
        return "redirect:/admin/dashboard";
    }


    @GetMapping("/admin/create/create-group")
    public String showCreateGroupForm(Model model) {
        model.addAttribute("groupFormDto", new GroupFormDto("", null, null));
        model.addAttribute("departments", departmentService.findAllDepartmentAsList());
        model.addAttribute("teachers", teacherService.findAllTeachersAsList());
        return "admin/create/create-group";
    }

    @PostMapping("/admin/create/create-group")
    public String createGroup(@ModelAttribute("groupFormDto") GroupFormDto dto) {
        groupService.createGroup(groupService.registerGroup(dto));
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/create/create-room")
    public String showCreateRoomForm(Model model) {
        model.addAttribute("roomFormDto", new RoomFormDto(null, "", ""));
        return "admin/create/create-room";
    }

    @PostMapping("/admin/create/create-room")
    public String createRoom(@ModelAttribute("roomFormDto") RoomFormDto dto) {
        roomService.createRoom(roomService.registerRoom(dto));
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/create/create-schedule")
    public String showCreateScheduleForm(Model model) {
        model.addAttribute("scheduleFormDto", new ScheduleFormDto(null, null, null,
                null, null, null, null, null));
        model.addAttribute("groups", groupService.findAllGroups());
        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("teachers", teacherService.findAllTeachersAsList());
        model.addAttribute("rooms", roomService.findAllRoomsAsList());
        return "admin/create/create-schedule";
    }

    @PostMapping("/admin/create/create-schedule")
    public String createSchedule(@ModelAttribute("scheduleFormDto") ScheduleFormDto dto) {
        Schedule schedule = scheduleService.registerSchedule(dto);
        scheduleService.createSchedule(schedule);
        return "redirect:/admin/dashboard";
    }


}
