package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoleFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.UserCreateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.AdminService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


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
                "course"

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




}
