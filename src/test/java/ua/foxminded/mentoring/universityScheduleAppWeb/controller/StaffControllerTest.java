package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StaffService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.DepartmentTestDataFactory;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.TeacherTestDataFactory;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@ExtendWith(SpringExtension.class)
@WebMvcTest(StaffController.class)
class StaffControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StaffService staffService;

    @Test
    void showStaffHome_ShouldReturnLogsPage() throws Exception {
        AuditDto auditDto = new AuditDto(1L,
                LocalDateTime.of(2025, 7, 4, 10, 0),
                "testUser",
                "ASSIGNED_STUDENT",
                "Course",
                "message"
        );
        PageImpl<AuditDto> page = new PageImpl<>(List.of(auditDto));

        Mockito.when(staffService.getHistory(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/staff/staff-home"))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/staff-home"))
                .andExpect(model().attributeExists("logsPage"));
    }

    @Test
    void showAssignStudent_ShouldReturnViewModelAttributes() throws Exception {
        Long id = 3L;

        mockMvc.perform(get("/staff/course/assign-student-to-course/{id}", id))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/course/assign-student-to-course"))
                .andExpect(model().attribute("courseId", id));
    }

    @Test
    void showRemoveStudent_ShouldReturnViewModelAttributes() throws Exception {
        Long id = 5L;
        mockMvc.perform(get("/staff/course/remove-student-from-course/{id}", id))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/course/remove-student-from-course"))
                .andExpect(model().attribute("courseId", id));
    }

    @Test
    void assignStudent_ShouldCallServiceAndRedirect() throws Exception {
        Long courseId = 1L;
        Long studentId = 10L;

        mockMvc.perform(post("/staff/course/assign-student-to-course/{id}", courseId)
                        .param("studentId", studentId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/staff-home"));

        verify(staffService).addStudentToCourse(studentId, courseId);
    }

    @Test
    void removeStudent_ShouldCallServiceAndRedirect() throws Exception {
        Long courseId = 2L;
        Long studentId = 20L;

        mockMvc.perform(post("/staff/course/remove-student-from-course/{id}", courseId)
                        .param("studentId", studentId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/staff-home"));

        verify(staffService).removeStudentFromCourse(studentId, courseId);
    }

    @Test
    void createGroup_ShouldReturnViewModelAttributes() throws Exception {
        Page<DepartmentViewDto> departmentsPage = new PageImpl<>(List.of(
                DepartmentTestDataFactory.createRandomDepartmentViewDto()
        ));
        Page<TeacherViewDto> teachersPage = new PageImpl<>(List.of(
                TeacherTestDataFactory.createRandomTeacherViewDto()
        ));

        when(staffService.findAllDepartments(any(Pageable.class))).thenReturn(departmentsPage);
        when(staffService.findAllTeachers(any(Pageable.class))).thenReturn(teachersPage);

        mockMvc.perform(get("/staff/group/create-group"))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/group/create-group"))
                .andExpect(model().attributeExists("groupFormDto"))
                .andExpect(model().attributeExists("departmentsPage"))
                .andExpect(model().attributeExists("teachersPage"))
                .andExpect(model().attribute("departmentsPage", departmentsPage))
                .andExpect(model().attribute("teachersPage", teachersPage));

        verify(staffService).findAllDepartments(any(Pageable.class));
        verify(staffService).findAllTeachers(any(Pageable.class));


    }
}