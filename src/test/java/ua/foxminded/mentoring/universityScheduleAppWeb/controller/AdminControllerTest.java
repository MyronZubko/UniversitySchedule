package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.AdminService;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;




@WebMvcTest(AdminController.class)
class AdminControllerTest {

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

        when(adminService.findAllRoleDtos(any(Pageable.class))).thenReturn(pageRole);

        mockMvc.perform(get("/admin/user/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user/create"))
                .andExpect(model().attributeExists( "userCreateDto","rolesPage"))
                .andExpect(model().attribute("rolesPage", pageRole))
                .andExpect(model().attribute("userCreateDto", dto ));

    }

    @Test
    void createUser_ShouldReturnViewWithModelAttribute() throws Exception {

        UserCreateDto dto = UserCreateDto.builder()
                .withUserName("Tralalelo")
                .withPassword("Trulala")
                .withRoles(Set.of("STUDENT"))
                .build();


        mockMvc.perform(post("/admin/user/create")
                        .with(csrf())
                        .param("userName", "Tralalelo")
                        .param("password", "Trulala")
                        .param("roles", "STUDENT"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));

        verify(adminService).createNewUser(dto);

    }

    @Test
    void showCreateCourseForm_ShouldReturnModelViewAttributes() throws Exception {

        DepartmentViewDto depDto = new DepartmentViewDto(
                1L,
                "Human",
                "Archer department");
        PageImpl<DepartmentViewDto> page = new PageImpl<>(List.of(depDto));

        when(adminService.findAllDepartmentDtos(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/admin/course/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/course/create"))
                .andExpect(model().attributeExists("courseFormDto", "departmentsPage"))
                .andExpect(model().attribute("departmentsPage", page));

        verify(adminService).findAllDepartmentDtos(any(Pageable.class));
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    void createCourse_ShouldReturnViewWithAttribute() throws Exception{

        CourseFormDto courseFormDto = CourseFormDto.builder()
                .withCourseName("Drive")
                .withCourseDescription("Safety Drive")
                .withDepartmentId(3L)
                .withTeacherInstructor(Collections.emptySet())
                .build();

        mockMvc.perform(post("/admin/course/create")
                        .with(csrf())
                        .param("courseName", "Drive")
                        .param("courseDescription", "Safety Drive")
                        .param("departmentId", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));


        verify(adminService).createNewCourse(any(CourseFormDto.class));

        ArgumentCaptor<CourseFormDto> captor = ArgumentCaptor.forClass(CourseFormDto.class);
        verify(adminService).createNewCourse(captor.capture());
        assertEquals("Drive", captor.getValue().courseName());

    }

    @Test
    void showUpdateFormCourse() throws Exception {
        Long id = 5L;
        CourseUpdateDto updateDto = CourseUpdateDto.builder()
                .withId(id)
                .withCourseName("Bla")
                .withCourseDescription("Bla Dva")
                .withDepartmentId(3L)
                .withTeacherInstructorId(Set.of(4L,5L,9L))
                .build();

        DepartmentViewDto departmentViewDto = new DepartmentViewDto(
                5L,
                "Tea",
                "Black Tea"
        );

        PageImpl<DepartmentViewDto> pageDepartments = new PageImpl<>(List.of(departmentViewDto));


        when(adminService.findCourseUpdateDtoById(any(Long.class))).thenReturn(updateDto);
        when(adminService.findAllDepartmentDtos(any(Pageable.class))).thenReturn(pageDepartments);


        mockMvc.perform(get("/admin/course/edit-description")
                        .param("courseId",id.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/course/edit-description"))
                .andExpect(model().attributeExists("courseUpdateDto", "departments"))
                .andExpect(model().attribute("courseUpdateDto", updateDto))
                .andExpect(model().attribute("departments", pageDepartments));


        verify(adminService).findCourseUpdateDtoById(any(Long.class));
        verify(adminService).findAllDepartmentDtos(any(Pageable.class));


    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    void updateCourseDescription_ShouldReturnViewModelAttribute() throws  Exception {
        Long id = 9L;

        CourseUpdateDto newUpdateDto = CourseUpdateDto.builder()
                .withId(id)
                .withCourseName("New Bla")
                .withCourseDescription("New Bla Dva")
                .withDepartmentId(6L)
                .build();

        mockMvc.perform(post("/admin/course/edit-description").
                        param("courseId", id.toString())
                .param("courseName", "New Bla")
                .param("courseDescription", "New Bla Dva")
                .param("departmentId", "6"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));


        ArgumentCaptor<CourseUpdateDto> captor = ArgumentCaptor.forClass(CourseUpdateDto.class);
        verify(adminService).updateCourseDescriptionById(eq(id), captor.capture());

        CourseUpdateDto capturedDto = captor.getValue();
        assertEquals("New Bla", capturedDto.courseName());
        assertEquals("New Bla Dva", capturedDto.courseDescription());

    }


}
