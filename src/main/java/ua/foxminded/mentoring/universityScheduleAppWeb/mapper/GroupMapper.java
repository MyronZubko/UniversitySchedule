package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

import java.util.List;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface GroupMapper {
    @Mapping(source = "academicAdvisor.id", target = "teacherId")
    @Mapping(source = "department.id", target = "departmentId")
    GroupViewDto toGroupViewDto(Group group);
    @Mapping(source = "department.id", target = "departmentId")
    GroupUpdateDto toGroupUpdateDto(Group group);

    List<GroupViewDto> toDtoList(List<Group> groups);

    default Page<GroupViewDto> toDtoPage(Page<Group> page) {
        return page.map(this::toGroupViewDto);
    }

    @Mapping(source = "teacher", target = "academicAdvisor")
    @Mapping(target = "id", ignore = true)
    @Mapping(source = "department", target = "department")
    Group toEntity(GroupFormDto dto, Teacher teacher, Department department);
}
