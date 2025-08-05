package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {
    DepartmentViewDto toDto(Department department);

    List<DepartmentViewDto> toDtoList(List<Department> departments);

    default Page<DepartmentViewDto> toDtoPage(Page<Department> page) {
        return page.map(this::toDto);
    }
    @Mapping(target = "id", ignore = true)
    Department toEntity(DepartmentFormDto dto);
}
