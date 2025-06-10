package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import jakarta.persistence.Table;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.GroupMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.GroupService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.GroupTestDataFactory;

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

    private Group group;
    private GroupDto dto;
    private Page<Group> groupPage;

    @BeforeEach
    void setUp(){
        group = GroupTestDataFactory.createDefaultGroup();
        group.setId(7L);

        dto = GroupDto.builder()
                .id(7L)
                .groupName(group.getGroupName())
                .academicAdvisorId(group.getAcademicAdvisor().getId())
                .departmentId(group.getDepartment().getId())
                .build();

        groupPage = new PageImpl<>(List.of(group));
    }

    @Test
    void listGroups_ShouldReturnViewWithModelAttributes() throws Exception{
        when(groupService.getAllGroups(any(Pageable.class))).thenReturn(groupPage);
        when(groupMapper.toDto(group)).thenReturn(dto);

        mockMvc.perform(get("/groups"))
                .andExpect(status().isOk())
                .andExpect(view().name("groups"))
                .andExpect(model().attributeExists("groups", "page"))
                .andExpect(model().attribute("groups", contains(dto)));

        verify(groupService).getAllGroups(any(Pageable.class));
        verify(groupMapper).toDto(group);
    }

}
