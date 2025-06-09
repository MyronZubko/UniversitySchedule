package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.GroupService;

import java.util.List;
@Controller
public class GroupController {
    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;

    }

    @GetMapping("/groups")
    public String listGroups(
        @PageableDefault(size = 10, sort = "groupName") Pageable pageable,
                Model model){
        Page<Group> page = groupService.getAllGroups(pageable);

        model.addAttribute("groups", page.getContent());
        model.addAttribute("page", page);
        return "groups";
    }
}
