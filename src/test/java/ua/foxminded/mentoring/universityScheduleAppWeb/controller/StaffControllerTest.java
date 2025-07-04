package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StaffService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StaffController.class)
class StaffControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StaffService staffService;

    @Test
    @DisplayName("GET /staff/staff-home should return staff-home view with logsPage")
    void showStaffHome_ShouldReturnLogsPage() throws Exception {
        var auditDto = new AuditDto(1L,
                LocalDateTime.of(2025, 7, 4, 10, 0),
                "testUser",
                "ASSIGNED_STUDENT",
                "Course"
        );
        var page = new PageImpl<>(List.of(auditDto));

        Mockito.when(staffService.getHistory(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/staff/staff-home"))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/staff-home"))
                .andExpect(model().attributeExists("logsPage"));
    }

    @Test
    @DisplayName("GET /staff/edit/assign-student-to-course/{id} should return correct view and model")
    void showAssignStudent_ShouldReturnViewModelAttributes() throws Exception {
        Long id = 3L;

        mockMvc.perform(get("/staff/edit/assign-student-to-course/{id}", id))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/edit/assign-student-to-course"))
                .andExpect(model().attribute("courseId", id));
    }

    @Test
    @DisplayName("GET /staff/edit/reassign-student-from-course/{id} should return correct view and model")
    void showReassignStudent_ShouldReturnViewModelAttributes() throws Exception {
        Long id = 5L;
        mockMvc.perform(get("/staff/edit/reassign-student-from-course/{id}", id))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/edit/reassign-student-from-course"))
                .andExpect(model().attribute("courseId", id));
    }

    @Test
    @DisplayName("POST /staff/edit/assign-student-to-course/{id} should call service and redirect")
    void assignStudent_ShouldCallServiceAndRedirect() throws Exception {
        Long courseId = 1L;
        Long studentId = 10L;

        mockMvc.perform(post("/staff/edit/assign-student-to-course/{id}", courseId)
                        .param("studentId", studentId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/staff-home"));

        verify(staffService).addStudentToCourse(studentId, courseId);
    }

    @Test
    @DisplayName("POST /staff/edit/reassign-student-from-course/{id} should call service and redirect")
    void reassignStudent_ShouldCallServiceAndRedirect() throws Exception {
        Long courseId = 2L;
        Long studentId = 20L;

        mockMvc.perform(post("/staff/edit/reassign-student-from-course/{id}", courseId)
                        .param("studentId", studentId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/staff-home"));

        verify(staffService).removeStudentFromCourse(studentId, courseId);
    }
}