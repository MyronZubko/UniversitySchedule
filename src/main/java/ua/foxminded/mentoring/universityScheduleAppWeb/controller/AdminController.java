package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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


import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentFormWithEmailDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.UserCreateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.LessonSlotFormDto;

import ua.foxminded.mentoring.universityScheduleAppWeb.service.AdminService;

import java.util.Set;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public String getDashboard(
            @PageableDefault(size = 10, sort = "timestamp") Pageable pageable,
            Model model) {
        Page<AuditDto> logsPage = adminService.getHistory(pageable);
        model.addAttribute("logsPage", logsPage);
        return "admin/dashboard";
    }

    @GetMapping("/user/create")
    public String showCreateUserForm(Model model, Pageable pageable) {
        model.addAttribute("userCreateDto", new UserCreateDto.Builder().build());
        model.addAttribute("rolesPage",adminService.findAllRoleDtos(pageable));
        return "admin/user/create";
    }

    @PostMapping("/user/create")
    public String createUser(@ModelAttribute("userCreateDto") UserCreateDto dto) {
        adminService.createNewUser(dto);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/student/create")
    public String showCreateStudentForm(Model model, Pageable pageable) {
        model.addAttribute("studentDto", new StudentFormDto.Builder().build());
        model.addAttribute("groupsPage", adminService.findAllGroupDtos(pageable));
        return "admin/student/create";
    }

    @PostMapping("/student/create")
    public String createStudent(@ModelAttribute("studentDto") StudentFormDto dto) {
        adminService.createNewStudent(dto);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/student/create-send-pass")
    public String showCreateStudentFormWithEmail(Model model, Pageable pageable) {
        model.addAttribute("studentDto", new StudentFormWithEmailDto.Builder().build());
        model.addAttribute("groupsPage", adminService.findAllGroupDtos(pageable));
        return "admin/student/create-send-pass";
    }

    @PostMapping("/student/create-send-pass")
    public String createStudentWithEmail(@ModelAttribute("studentDto") StudentFormWithEmailDto dto) {
        adminService.createNewStudentWithEmail(dto);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/teacher/create")
    public String showCreateTeacherForm(Model model) {
        model.addAttribute("teacherCreationDto", new TeacherFormDto.Builder().build());
        model.addAttribute("departmentsPage",
                adminService.findAllDepartmentDtos(PageRequest.of(0, 10)));
        return "admin/teacher/create";
    }

    @PostMapping("/teacher/create")
    public String createTeacher(@ModelAttribute("teacherCreationDto") TeacherFormDto dto) {
        adminService.createNewTeacher(dto);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/course/create")
    public String showCreateCourseForm(Model model, Pageable pageable) {
        model.addAttribute("courseFormDto", new CourseFormDto.Builder().build());
        model.addAttribute("departmentsPage",
                adminService.findAllDepartmentDtos(pageable));
        return "admin/course/create";
    }

    @PostMapping("/course/create")
    public String createCourse(@ModelAttribute("courseFormDto") CourseFormDto dto) {
        adminService.createNewCourse(dto);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/course/edit-description")
    public String showUpdateFormCourse(@RequestParam("courseId") Long courseId, Model model, Pageable pageable) {
        model.addAttribute("courseUpdateDto", adminService.findCourseUpdateDtoById(courseId));
        model.addAttribute("departments", adminService.findAllDepartmentDtos(pageable));
        return "admin/course/edit-description";
    }

    @PostMapping("/course/edit-description")
    public String updateCourseDescription(@RequestParam("courseId") Long courseId
            , @ModelAttribute("courseUpdateDto") CourseUpdateDto dto) {
        adminService.updateCourseDescriptionById(courseId, dto);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/course/edit-teachers")
    public String showUpdateTeachersInCourse(@RequestParam("courseId") Long courseId,
                                             Model model, Pageable pageable) {
        model.addAttribute("courseId", courseId);
        model.addAttribute("teacherInstructorIds", adminService.findCourseUpdateDtoById(courseId).teacherInstructorId());
        model.addAttribute("teachers", adminService.findAllTeacherDtos(pageable));
        return "admin/course/edit-teachers";
    }

    @PostMapping("/course/edit-teachers")
    public String updateTeacherInCourse(@RequestParam("courseId") Long courseId,
                                        @RequestParam(value = "teacherInstructorIds", required = false) Set<Long> teacherInstructorIds) {
        adminService.updateTeachersInCourse(courseId, teacherInstructorIds);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/course/delete")
    public String deleteCourse(@RequestParam("courseId") Long courseId) {
        adminService.deleteCourseById(courseId);
        return "redirect:/courses";
    }

    @PostMapping("/group/delete")
    public String deleteGroup(@RequestParam("groupId") Long groupId){
        adminService.deleteGroupById(groupId);
        return "redirect:/groups";
    }
    @PostMapping("/student/delete")
    public String deleteStudent(@RequestParam("studentId") Long studentId){
        adminService.deleteStudentById(studentId);
        return "redirect:/students";
    }


    @GetMapping("/department/create")
    public String showCreateDepartmentForm(Model model) {
        model.addAttribute("departmentFormDto",
                new DepartmentFormDto.Builder().build());
        return "admin/department/create";
    }

    @PostMapping("/department/create")
    public String createDepartment(@ModelAttribute("departmentFormDto") DepartmentFormDto dto) {
        adminService.createNewDepartment(dto);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/group/create")
    public String showCreateGroupForm(Model model, Pageable pageable) {
        model.addAttribute("groupFormDto", new GroupFormDto.Builder().build());
        model.addAttribute("departmentsPage",
                adminService.findAllDepartmentDtos(pageable));
        model.addAttribute("teachersPage",
                adminService.findAllTeacherDtosWithoutGroup(pageable));
        return "admin/group/create";
    }

    @PostMapping("/group/create")
    public String createGroup(@ModelAttribute("groupFormDto") GroupFormDto dto) {
        adminService.createNewGroup(dto);
        return "redirect:/admin/dashboard";
    }



    @GetMapping("/room/create")
    public String showCreateRoomForm(Model model) {
        model.addAttribute("roomFormDto", new RoomFormDto.Builder().build());
        return "admin/room/create";
    }

    @PostMapping("/room/create")
    public String createRoom(@ModelAttribute("roomFormDto") RoomFormDto dto) {
        adminService.createNewRoom(dto);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/schedule/create")
    public String showCreateScheduleForm(Model model, Pageable pageable) {
        model.addAttribute("scheduleFormDto", new ScheduleFormDto.Builder().build());
        model.addAttribute("groupsPage",
                adminService.findAllGroupDtos(pageable));
        model.addAttribute("coursesPage",
                adminService.findAllCourseDto(pageable));
        model.addAttribute("teachersPage",
                adminService.findAllTeacherDtos(pageable));
        model.addAttribute("roomsPage",
                adminService.findAllRoomDtos(pageable));
        model.addAttribute("lessonSlotsPage",
                adminService.findAllLessonSlotDtos(pageable));
        return "admin/schedule/create";
    }

    @PostMapping("/schedule/create")
    public String createSchedule(@ModelAttribute("scheduleFormDto") ScheduleFormDto dto) {
        adminService.createNewSchedule(dto);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/student/description")
    public String showStudentDescription(@RequestParam("studentId") Long studentId,
                                         Model model){
        StudentViewDto student = adminService.findStudentViewDtoById(studentId);
        model.addAttribute("student", student);
        return "admin/student/description";

    }

    @GetMapping("/lesson-slot/create")
    public String showCreateLessonSlotForm(Model model, Pageable pageable) {
        model.addAttribute("lessonSlotFormDto", new LessonSlotFormDto.Builder().build());

        return "admin/lesson-slot/create";
    }

    @PostMapping("/lesson-slot/create")
    public String createLessonSlot(@ModelAttribute("lessonSlotFormDto") LessonSlotFormDto dto) {
        adminService.createLessonSlot(dto);
        return "redirect:/admin/dashboard";
    }
}
