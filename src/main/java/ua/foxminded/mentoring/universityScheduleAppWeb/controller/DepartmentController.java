package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.DepartmentService;

@Controller
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping("/departments")
    public String listDepartments(
            @PageableDefault(size = 10, sort = "departmentName") Pageable pageable,
            Model model) {
        Page<DepartmentViewDto> page = departmentService.findAllDepartmentDtos(pageable);

        model.addAttribute("departments", page.getContent());
        model.addAttribute("page", page);
        return "departments";
    }

}
