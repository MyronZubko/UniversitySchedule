package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {

    DepartmentDto toDto(Department department);

    List<DepartmentDto> toDtoList(List<Department> departments);

    default Page<DepartmentDto> toDtoPage(Page<Department> page) {
        return page.map(this::toDto);

    }
    @Mapping(source = "department", target = "department")
    Department toEntity(DepartmentFormDto dto);
}
