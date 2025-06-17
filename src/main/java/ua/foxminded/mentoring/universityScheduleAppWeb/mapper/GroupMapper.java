package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GroupMapper {
    @Mapping(source = "academicAdvisor.id", target = "teacherId")
    @Mapping(source = "department.id", target = "departmentId")
    GroupDto toDto(Group group);

    List<GroupDto> toDtoList(List<Group> groups);

    default Page<GroupDto> toDtoPage(Page<Group> page) {
        return page.map(this::toDto);
    }

    @Mapping(source = "teacher", target = "academicAdvisor")
    @Mapping(target = "id", ignore = true)
    Group toEntity(GroupFormDto dto, Teacher teacher, Department department);
}
