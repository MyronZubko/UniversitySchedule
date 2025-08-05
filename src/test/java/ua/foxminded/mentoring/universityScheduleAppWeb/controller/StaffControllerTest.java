package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StaffService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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

        mockMvc.perform(get("/staff/home"))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/home"))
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
                .andExpect(redirectedUrl("/staff/home"));

        verify(staffService).addStudentToCourse(studentId, courseId);
    }

    @Test
    void removeStudent_ShouldCallServiceAndRedirect() throws Exception {
        Long courseId = 2L;
        Long studentId = 20L;

        mockMvc.perform(post("/staff/course/remove-student-from-course/{id}", courseId)
                        .param("studentId", studentId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/home"));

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

        when(staffService.findAllDepartmentDtos(any(Pageable.class))).thenReturn(departmentsPage);
        when(staffService.findAllTeacherDtosWithoutGroup(any(Pageable.class))).thenReturn(teachersPage);

        mockMvc.perform(get("/staff/group/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/group/create"))
                .andExpect(model().attributeExists("groupFormDto"))
                .andExpect(model().attributeExists("departmentsPage"))
                .andExpect(model().attributeExists("teachersPage"))
                .andExpect(model().attribute("departmentsPage", departmentsPage))
                .andExpect(model().attribute("teachersPage", teachersPage));

        verify(staffService).findAllDepartmentDtos(any(Pageable.class));
        verify(staffService).findAllTeacherDtosWithoutGroup(any(Pageable.class));


    }


    @Test
    void createGroup_ShouldCreateAndRedirect() throws Exception {
        GroupFormDto dto = GroupTestDataFactory.randomGroupFormDto();

        mockMvc.perform(post("/staff/group/create")
                        .with(csrf())
                        .param("groupFormDto.groupName", dto.groupName())
                        .param("groupFormDto.departmentId", dto.departmentId().toString())
                        .param("groupFormDto.teacherId", dto.teacherId().toString()))

                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home"));
        verify(staffService).createNewGroup(any(GroupFormDto.class));
    }

    @Test
    void showAddStudentToGroup_ShouldReturnViewAdnModelAttribute() throws Exception {

        Long groupId = 3L;

        mockMvc.perform(get("/staff/group/add-student-to-group")
                        .param("groupId", String.valueOf(groupId)))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/group/add-student-to-group"))
                .andExpect(model().attributeExists("groupId"))
                .andExpect(model().attribute("groupId", groupId));

    }

    @Test
    void addStudentToGroup_ShouldAddStudentToGroupAndRedirect() throws Exception{
        Long groupId = 3L;
        Long studentId = 7L;

        mockMvc.perform(post("/staff/group/add-student-to-group")
                .param("groupId", groupId.toString())
                .param("studentId", studentId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/home"));
        verify(staffService).addStudentToGroup(studentId,groupId);
    }


    @Test
    void showRemoveStudentFromGroup_ShouldReturnViewAndModelAttribute() throws Exception {
        Long groupId = 2L;

        mockMvc.perform(get("/staff/group/remove-student-from-group")
                        .param("groupId", groupId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/group/remove-student-from-group"))
                .andExpect(model().attributeExists("groupId"))
                .andExpect(model().attribute("groupId", groupId));
    }



    @Test
    void showChangeAcademicAdvisor_ShouldReturnViewAndModel() throws Exception {
        Long groupId = 3L;

        Page<TeacherViewDto> teachersPage = new PageImpl<>(List.of(TeacherTestDataFactory.createRandomTeacherViewDto()));

        when(staffService.findAllTeacherDtosWithoutGroup(any(Pageable.class))).thenReturn(teachersPage);

        mockMvc.perform(get("/staff/group/change-academic-advisor")
                        .param("groupId", groupId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/group/change-academic-advisor"))
                .andExpect(model().attribute("groupId", groupId))
                .andExpect(model().attributeExists("teachers"))
                .andExpect(model().attribute("teachers", teachersPage.getContent()));

        verify(staffService).findAllTeacherDtosWithoutGroup(any(Pageable.class));
    }

    @Test
    void changeAcademicAdvisor_ShouldCallServiceAndRedirect() throws Exception {
        Long groupId = 1L;
        Long teacherId = 2L;

        mockMvc.perform(post("/staff/group/change-academic-advisor")
                        .with(csrf())
                        .param("groupId", groupId.toString())
                        .param("teacherId", teacherId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/home"));

        verify(staffService).changeAcademicAdvisor(groupId, teacherId);
    }

    @Test
    void showEditGroupDescription_ShouldReturnViewAndModel() throws Exception {
        Long groupId = 10L;
        GroupUpdateDto dto = GroupTestDataFactory.randomGroupUpdateDto();
        Page<DepartmentViewDto> departments = new PageImpl<>(List.of(
                DepartmentTestDataFactory.createRandomDepartmentViewDto()));

        when(staffService.findGroupUpdateDtoById(groupId)).thenReturn(dto);
        when(staffService.findAllDepartmentDtos(any(Pageable.class))).thenReturn(departments);

        mockMvc.perform(get("/staff/group/edit-description")
                        .param("groupId", groupId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/group/edit-description"))
                .andExpect(model().attribute("groupId", groupId))
                .andExpect(model().attribute("groupUpdateDto", dto))
                .andExpect(model().attribute("departments", departments));

        verify(staffService).findGroupUpdateDtoById(groupId);
        verify(staffService).findAllDepartmentDtos(any(Pageable.class));
    }

    @Test
    void showStudentDescription_ShouldReturnViewAndModel() throws Exception {
        StudentViewDto dto = StudentTestDataFactory.createRandomStudentViewDto();

        when(staffService.findStudentViewDtoById(any(Long.class))).thenReturn(dto);

        mockMvc.perform(get("/staff/student/description").param("studentId", dto.id().toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/student/description"))
                .andExpect(model().attribute("student", dto));
        verify(staffService).findStudentViewDtoById(dto.id());
    }

    @Test
    void showStudentCourses_ShouldReturnViewAndModel() throws Exception {
        Long studentId = 45L;
        CourseViewDto dto = CourseTestDataFactory.createRandomCourseViewDto();
        CourseViewDto dtoTwo = CourseTestDataFactory.createRandomCourseViewDto();

        PageImpl<CourseViewDto> courses = new PageImpl<>(List.of(dtoTwo, dto));

        when(staffService.findAllCourseDtosByStudentId(any(Long.class), any(Pageable.class))).thenReturn(courses);
        mockMvc.perform(get("/staff/student/courses")
                        .param("studentId", studentId.toString() ))
                .andExpect(status().isOk())
                .andExpect(view().name("student/courses"))
                .andExpect(model().attributeExists("studentId", "courses"))
                .andExpect(model().attribute("courses", courses));

        verify(staffService).findAllCourseDtosByStudentId(any(Long.class), any(Pageable.class));

    }

    @Test
    void showEditStudentDescription_ShouldReturnViewAdnModel() throws Exception {
        Long studentId = 45L;
        StudentUpdateDto studentDto = StudentTestDataFactory.createRandomStudentUpdateDto();
        GroupViewDto groupDto = GroupTestDataFactory.createRandomGroupViewDto();
        GroupViewDto groupDtoTwo = GroupTestDataFactory.createRandomGroupViewDto();
        PageImpl<GroupViewDto> page = new PageImpl<>(List.of(groupDtoTwo, groupDto));

        when(staffService.findStudentUpdateDto(any(Long.class))).thenReturn(studentDto);
        when(staffService.findAllGroupDtos(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/staff/student/edit-description")
                .param("studentId", studentId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("staff/student/edit-description"))
                .andExpect(model().attributeExists("studentId", "studentUpdateDto", "groups"))
                .andExpect(model().attribute("studentUpdateDto", studentDto))
                .andExpect(model().attribute("groups", page));

        verify(staffService).findStudentUpdateDto(any(Long.class));
        verify(staffService).findAllGroupDtos(any(Pageable.class));
    }
}


