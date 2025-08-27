package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.UserCreateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.User;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface UserMapper {
    @Mapping(target = "roles", expression = "java(mapRolesToString(user.getRoles()))")
    UserCreateDto toCreateDto(User user);

    default Set<String> mapRolesToString(Set<Role> roles){
        return roles.stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
    }
    List<UserCreateDto> toDtoList(List<Teacher> teachers);

    default Page<UserCreateDto> toDtoPage(Page<User> page){
        return page.map(this::toCreateDto);
    }
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "roles", source = "roles")
    User toEntity(UserCreateDto dto, Set<Role> roles);

}
