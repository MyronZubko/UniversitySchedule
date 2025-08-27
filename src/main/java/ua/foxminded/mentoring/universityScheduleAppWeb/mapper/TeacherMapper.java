package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

import java.util.List;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface TeacherMapper {
    @Mapping(source = "department.departmentName", target = "departmentName")
    TeacherViewDto toDto(Teacher teacher);

    List<TeacherViewDto> toDtoList(List<Teacher> teachers);

    default Page<TeacherViewDto> toDtoPage(Page<Teacher> page) {
        return page.map(this::toDto);
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "department", source = "department")
    Teacher toEntity(TeacherFormDto dto, Department department);
}
