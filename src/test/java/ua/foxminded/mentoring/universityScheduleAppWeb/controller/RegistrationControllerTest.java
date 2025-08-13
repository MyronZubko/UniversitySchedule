package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentRegistrationDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StudentService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.StudentTestDataFactory;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(RegistrationController.class)
class RegistrationControllerTest {

    @Autowired
    private MockMvc mockMvc;
    
    @MockitoBean
    private StudentService studentService;

    @Test
    void showRegistrationForm_ShouldReturnViewAndModelAttribute() throws Exception{
        StudentRegistrationDto dto = StudentRegistrationDto.builder().build();

        mockMvc.perform(get("/registration"))
                .andExpect(status().isOk())
                .andExpect(view().name("registration"))
                .andExpect(model().attributeExists("studentRegistrationDto"))
                .andExpect(model().attribute("studentRegistrationDto", dto));
    }

    @Test
    void registryStudent_ShouldSaveNewStudent() throws Exception {
        StudentRegistrationDto dto = StudentTestDataFactory.createRandomStudentRegistrationDto();

        mockMvc.perform(post("/registration")
                .with(csrf())
                .param("firstName", dto.firstName())
                .param("lastName", dto.lastName())
                .param("userName", dto.userName())
                .param("password", dto.password())
                .param("matchingPassword", dto.matchingPassword()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verify(studentService).registryStudent(any(StudentRegistrationDto.class));
    }
}
