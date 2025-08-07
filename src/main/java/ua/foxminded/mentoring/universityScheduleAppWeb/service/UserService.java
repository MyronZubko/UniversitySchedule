package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.UserCreateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.User;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.UserMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.UserRepository;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuditLogService auditLogService, RoleService roleService,
                       UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
        this.roleService = roleService;
        this.userMapper = userMapper;
    }

    public User findById(Long id) {
        return userRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("User with ID " + id + " not found"));
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void createUser(UserCreateDto dto) {
        User user = prepareUser(dto);
        User sevedUser = userRepository.save(user);
        auditLogService.logSuccess("User", sevedUser.getId().toString(), "create");
    }

    private User prepareUser(UserCreateDto dto) {
        Set<Role> roles = getRoles(dto);
        User user = userMapper.toEntity(dto, roles);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return user;
    }

    private Set<Role> getRoles(UserCreateDto dto) {
        return dto.roles().stream()
                .map(roleService::getByName)
                .collect(Collectors.toSet());
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteById(Long id) {
        userRepository.deleteById(id);
        auditLogService.logSuccess("User", id.toString(),"delete");

    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void updateUser(Long id, UserCreateDto dto) {
        User existingUser = findById(id);
        Set<Role> roles = getRoles(dto);

        existingUser.setUserName(dto.userName());
        existingUser.setRoles(roles);

        auditLogService.logSuccess("User", id.toString(), "update");
    }

    @Transactional
    public void changePassword(Long userId, String newPassword) {
        User user = findById(userId);

        user.setPassword(passwordEncoder.encode(newPassword));
    }


}
