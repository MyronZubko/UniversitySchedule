package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.GroupMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.GroupService;

@Controller
public class GroupController {
    private final GroupService groupService;
    private final GroupMapper groupMapper;

    public GroupController(GroupService groupService, GroupMapper groupMapper) {
        this.groupService = groupService;
        this.groupMapper = groupMapper;
    }

    @GetMapping("/groups")
    public String listGroups(
            @PageableDefault(size = 10, sort = "groupName") Pageable pageable,
            Model model) {
        Page<GroupViewDto> page = groupService.getAllGroups(pageable)
                .map(groupMapper::toGroupViewDto);

        model.addAttribute("groups", page.getContent());
        model.addAttribute("page", page);
        return "groups";
    }

    @GetMapping("/group/group-page")
    public String showGroupPage(@RequestParam("groupId") Long groupId,
                                Model model){
        model.addAttribute("group", groupService.findGroupDtoById(groupId));
        return "group/group-page";
    }



}
