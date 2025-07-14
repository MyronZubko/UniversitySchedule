package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.AdminService;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;



@ExtendWith(SpringExtension.class)
@WebMvcTest(AdminController.class)
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminService adminService;

    @Test
    void getDashboard_ShouldReturnLogsPage() throws Exception{
        AuditDto auditDto = new AuditDto(
                1L,
                LocalDateTime.of(2025, 7, 5, 2,45),
                "test",
                "CREATE",
                "course",
                "message"

        );
        PageImpl<AuditDto> page = new PageImpl<>(List.of(auditDto));

        when(adminService.getHistory(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attributeExists("logsPage"));
    }

    @Test
    void showCreateUserForm_ShouldReturnViewModelsAttribute() throws Exception{
        RoleFormDto rfDto = new RoleFormDto("MAIN");
        PageImpl<RoleFormDto> pageRole = new PageImpl<>(List.of(rfDto));

        UserCreateDto dto = UserCreateDto.builder().build();

        when(adminService.findAllRoles(any(Pageable.class))).thenReturn(pageRole);

        mockMvc.perform(get("/admin/create/create-user"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/create/create-user"))
                .andExpect(model().attributeExists( "userCreateDto","rolesPage"))
                .andExpect(model().attribute("rolesPage", pageRole))
                .andExpect(model().attribute("userCreateDto", dto ));

    }

    @Test
    void createUser_ShouldReturnViewWithModelAttribute() throws Exception{

        UserCreateDto dto = UserCreateDto.builder()
                .userName("Tralalelo")
                .password("Trulala")
                .roles(Set.of("STUDENT"))
                .build();

        when(adminService.registerNewUser(any(UserCreateDto.class))).thenReturn(dto);

        mockMvc.perform(post("/admin/create/create-user")
                .param("userName", "Tralalelo")
                .param("password", "Trulala")
                        .param("roles", "STUDENT"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));

        verify(adminService).registerNewUser(dto);

    }

    @Test
    void showCreateCourseForm_ShouldReturnModelViewAttributes() throws Exception {


        DepartmentViewDto depDto = new DepartmentViewDto(
                1L,
                "Human",
                "Archer department");
        PageImpl<DepartmentViewDto> page = new PageImpl<>(List.of(depDto));

        when(adminService.findAllDepartments(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/admin/create/create-course"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/create/create-course"))
                .andExpect(model().attributeExists("courseFormDto", "departmentsPage"))
                .andExpect(model().attribute("departmentsPage", page));

        verify(adminService).findAllDepartments(any(Pageable.class));
    }
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    void createCourse_ShouldReturnViewWithAttribute() throws Exception{
       TeacherViewDto teacherDto = new TeacherViewDto(
               1L,
               "Shrek",
               "Green",
               "FarFarAway"

       );
        CourseFormDto courseFormDto = CourseFormDto.builder()
                .courseName("Drive")
                .courseDescription("Safety Drive")
                .departmentId(3L)
                .teacherInstructor(Collections.emptySet())
                .build();


        when(adminService.registerNewCourse(any(CourseFormDto.class))).thenReturn(courseFormDto);

        mockMvc.perform(post("/admin/create/create-course")
                        .with(user("admin").roles("ADMIN"))
                        .param("courseName", "Drive")
                        .param("courseDescription", "Safety Drive")
                        .param("departmentId", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));


        verify(adminService).registerNewCourse(any(CourseFormDto.class));

    }

    @Test
    void showUpdateFormCourse() throws Exception {
        Long id = 5L;
        CourseUpdateDto updateDto = CourseUpdateDto.builder()
                .id(id)
                .courseName("Bla")
                .courseDescription("Bla Dva")
                .departmentId(3L)
                .teacherInstructorId(Set.of(4L,5L,9L))
                .build();

        DepartmentViewDto departmentViewDto = new DepartmentViewDto(
                5L,
                "Tea",
                "Black Tea"
        );

        PageImpl<DepartmentViewDto> pageDepartments = new PageImpl<>(List.of(departmentViewDto));

        TeacherViewDto teacherDto = new TeacherViewDto(
                1L,
                "Shrek",
                "Green",
                "FarFarAway"

        );
        PageImpl<TeacherViewDto> pageTeachers = new PageImpl<>(List.of(teacherDto));


        when(adminService.findCourseByIdUpdate(any(Long.class))).thenReturn(updateDto);
        when(adminService.findAllDepartments(any(Pageable.class))).thenReturn(pageDepartments);
        when(adminService.findAllTeachers(any(Pageable.class))).thenReturn(pageTeachers);

        mockMvc.perform(get("/admin/course/edit")
                        .param("courseId",id.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/course/edit"))
                .andExpect(model().attributeExists("courseUpdateDto", "departments", "teachers"))
                .andExpect(model().attribute("courseUpdateDto", updateDto))
                .andExpect(model().attribute("departments", pageDepartments))
                .andExpect(model().attribute("teachers", pageTeachers));

        verify(adminService).findCourseByIdUpdate(any(Long.class));
        verify(adminService).findAllDepartments(any(Pageable.class));
        verify(adminService).findAllTeachers(any(Pageable.class));

    }

    /*@WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    void updateCourse_ShouldReturnViewModelAttribute() throws  Exception {
        Long id = 9L;


        CourseUpdateDto newUpdateDto = CourseUpdateDto.builder()
                .id(id)
                .courseName("New Bla")
                .courseDescription("New Bla Dva")
                .departmentId(6L)
                .teacherInstructorId(Set.of(6L,7L,8L))
                .build();



        when(adminService.updateCourseDescriptionById(id, newUpdateDto)).thenReturn(newUpdateDto);

        mockMvc.perform(post("/admin/course/edit").
                        param("courseId", id.toString())
                .param("courseName", "New Bla")
                .param("courseDescription", "New Bla Dva")
                .param("departmentId", "6")
                .param("teacherInstructorId", "6", "7", "8"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));



        ArgumentCaptor<CourseUpdateDto> captor = ArgumentCaptor.forClass(CourseUpdateDto.class);

        verify(adminService).updateCourseDescriptionById(eq(id), captor.capture());
        CourseUpdateDto capturedDto = captor.getValue();
        assertEquals("New Bla", capturedDto.courseName());
        assertEquals("New Bla Dva", capturedDto.courseDescription());
        assertEquals(Set.of(6L,7L,8L), capturedDto.teacherInstructorId());
    }*/


}
