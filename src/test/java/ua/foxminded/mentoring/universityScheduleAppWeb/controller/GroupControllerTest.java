package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.GroupMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.GroupService;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.StudentService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.GroupTestDataFactory;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.StudentTestDataFactory;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@WebMvcTest(GroupController.class)
public class GroupControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GroupMapper groupMapper;

    @MockitoBean
    private GroupService groupService;

    @MockitoBean
    private StudentService studentService;

    private GroupTestDataFactory groupTestDataFactory;

    private Group group;
    private GroupViewDto dto;
    private Page<Group> groupPage;

    @BeforeEach
    void setUp(){
        groupTestDataFactory = new GroupTestDataFactory();
    }

    @Test
    void listGroups_ShouldReturnViewWithModelAttributes() throws Exception{
        group = GroupTestDataFactory.createDefaultGroup();
        group.setId(7L);

        dto = new GroupViewDto(7L,
                group.getGroupName(),
                group.getAcademicAdvisor().getId(),
                group.getDepartment().getId());

        groupPage = new PageImpl<>(List.of(group));

        when(groupService.getAllGroups(any(Pageable.class))).thenReturn(groupPage);
        when(groupMapper.toGroupViewDto(group)).thenReturn(dto);

        mockMvc.perform(get("/groups"))
                .andExpect(status().isOk())
                .andExpect(view().name("groups"))
                .andExpect(model().attributeExists("groups", "page"))
                .andExpect(model().attribute("groups", contains(dto)));

        verify(groupService).getAllGroups(any(Pageable.class));
        verify(groupMapper).toGroupViewDto(group);
    }

    @Test
    void showGroupPage_ShouldReturnViewModelAttributes() throws Exception{

        GroupViewDto dto = groupTestDataFactory.randomGroupViewDto();
        when(groupService.findGroupViewDtoById(any(Long.class))).thenReturn(dto);

        mockMvc.perform(get("/group/group-page")
                        .param("groupId", String.valueOf(dto.id())))
                .andExpect(status().isOk())
                .andExpect(view().name("group/group-page"))
                .andExpect(model().attributeExists("group"))
                .andExpect(model().attribute("group", dto));
        verify(groupService).findGroupViewDtoById(any(Long.class));

    }

    @Test
    void showStudentInGroup_ShouldReturnViewModelAttributes() throws Exception {
        Page<Student> page = StudentTestDataFactory.createStudentPage(2);
        Long groupId = 2L;
        when(studentService.findAllStudentBuGroup(any(Long.class), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/group/students")
                .param("groupId", String.valueOf(groupId)))
                .andExpect(status().isOk())
                .andExpect(view().name("group/students"))
                .andExpect(model().attributeExists("groupId", "students", "page"))
                .andExpect(model().attribute("groupId", groupId))
                .andExpect(model().attribute("students", page))
                .andExpect(model().attribute("page", page));

        verify(studentService).findAllStudentBuGroup(any(Long.class), any(Pageable.class));
    }
}
