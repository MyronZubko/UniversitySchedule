package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.springframework.stereotype.Component;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.UserCreateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.User;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.RoleService;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class UserManualMapper {

    private final RoleService roleService;

    public UserManualMapper(RoleService roleService) {
        this.roleService = roleService;
    }
    public User toEntity(UserCreateDto dto){
        Set<Role> roles = dto.roles().stream()
                .map(roleName -> roleService.getByName(roleName))
                .collect(Collectors.toSet());

        User user = new User();
        user.setUserName(dto.userName());
        user.setPassword(dto.password());
        user.setRoles(roles);

        return user;
    }
}
