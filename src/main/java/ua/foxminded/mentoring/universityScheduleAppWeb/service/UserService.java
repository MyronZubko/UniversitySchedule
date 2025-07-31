package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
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

import static org.springframework.util.StringUtils.capitalize;
import static ua.foxminded.mentoring.universityScheduleAppWeb.service.AuditLogService.getPastTense;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final Logger logger = LoggerFactory.getLogger(UserService.class);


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
        try {
            User sevedUser = userRepository.save(user);
            logSuccess(sevedUser.getId(), "create");
        } catch (DataIntegrityViolationException ex) {
            logFailure(dto.userName(), "create", ex);
            throw ex;
        }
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
        try {
            userRepository.deleteById(id);
            logSuccess(id, "delete");
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("User with ID " + id + " not found");
        } catch (DataIntegrityViolationException ex) {
            logFailure(id.toString(), "delete", ex);
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public User updateUser(Long id, UserCreateDto dto) {
        User existingUser = findById(id);
        Set<Role> roles = getRoles(dto);
        try {
            existingUser.setUserName(dto.userName());
            existingUser.setRoles(roles);
            userRepository.save(existingUser);
            logSuccess(id, "update");
            return existingUser;
        } catch (DataIntegrityViolationException ex) {
            logFailure(id.toString(), "update", ex);
            throw ex;
        }
    }

    @Transactional
    public void changePassword(Long userId, String newPassword) {
        User user = findById(userId);

        try {
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            logSuccess(userId, "update");
        } catch (Exception ex) {
            logFailure(userId.toString(), "update", ex);
            throw ex;
        }
    }


    private void logSuccess(Long id, String action) {
        logger.info("User with ID {} successfully {}.", id, action);
        auditLogService.log(
                capitalize(action) + " User",
                "User ID " + id,
                "Successfully " + getPastTense(action));
    }

    private void logFailure(String identifier, String action, Exception ex) {
        logger.error("Failed to {} user with ID {}: {} ", action, identifier, ex.getMessage());
        auditLogService.log(
                capitalize(action) + " User",
                "User ID " + identifier,
                "Failure " + getPastTense(action));

    }

}
