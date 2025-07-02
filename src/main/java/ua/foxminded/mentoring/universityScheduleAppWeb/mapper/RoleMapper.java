package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoleFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.UserCreateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;

import java.util.Set;
@Mapper(componentModel = "spring")
public interface RoleMapper {
    RoleFormDto toRoleFormDto (Role role);

    Set<RoleFormDto> toRoleSetDto (Set<Role> roles);

    default Page<RoleFormDto> toDtoPage(Page<Role> page) {
        return page.map(this::toRoleFormDto);
    }
}
