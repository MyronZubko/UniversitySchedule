package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.DepartmentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.DepartmentService;

@Controller
public class DepartmentController {

    private final DepartmentService departmentService;
    private final DepartmentMapper departmentMapper;

    public DepartmentController(DepartmentService departmentService, DepartmentMapper departmentMapper) {
        this.departmentService = departmentService;
        this.departmentMapper = departmentMapper;
    }

    @GetMapping("/departments")
    public String listDepartments(
            @PageableDefault(size = 10, sort = "departmentName") Pageable pageable,
            Model model) {
        Page<DepartmentDto> page = departmentService.findAllDepartment(pageable)
                .map(departmentMapper::toDto);

        model.addAttribute("departments", page.getContent());
        model.addAttribute("page", page);
        return "departments";
    }

}
