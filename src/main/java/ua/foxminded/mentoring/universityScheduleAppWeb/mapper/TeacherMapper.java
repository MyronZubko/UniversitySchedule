package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TeacherMapper {

    @Mapping(source = "department.departmentName", target = "departmentName")
    TeacherDto toDto(Teacher teacher);

    List<TeacherDto> toDtoList(List<Teacher> teachers);

    default Page<TeacherDto> toDtoPage(Page<Teacher> page) {
        return page.map(this::toDto);

    }


}
