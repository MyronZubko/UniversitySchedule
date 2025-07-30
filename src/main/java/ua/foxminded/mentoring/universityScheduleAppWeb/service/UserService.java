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

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final String SUCCESS = "Success";
    private final String FAILURE = "Failure";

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
            userRepository.save(user);
            logCreateUserSuccess(user);
        } catch (DataIntegrityViolationException ex) {
            logCreateUserFailure(user, ex);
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

    private void logCreateUserSuccess(User user) {
        logger.info("User with username {} successfully create.", user.getUserName());
        auditLogService.log(
                "Create user",
                "ID " + user.getId() + ", Name: " + user.getUserName(),
                SUCCESS);
    }

    private void logCreateUserFailure(User user, Exception ex) {
        logger.error("Failed to create User '{}': {}", user.getUserName(), ex.getMessage());
        auditLogService.log(
                "Create user",
                "ID " + user.getId() + ", Name: " + user.getUserName(),
                FAILURE);
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteById(Long id) {
        try {
            userRepository.deleteById(id);
            logDeleteUserByIdSuccess(id);
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("User with ID " + id + " not found");
        } catch (DataIntegrityViolationException ex) {
            logDeleteUserByIdFailure(id, ex);
            throw ex;
        }
    }

    public void logDeleteUserByIdSuccess(Long id) {
        logger.info("User with ID {} successfully deleted.", id);
        auditLogService.log(
                "Delete user",
                "ID " + id,
                SUCCESS);
    }

    public void logDeleteUserByIdFailure(Long id, Exception ex) {
        logger.error("Failed to delete user with ID '{}': {} ", id, ex.getMessage());
        auditLogService.log(
                "Delete user",
                "ID " + id,
                FAILURE);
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
            logUpdateUserByIdSuccess(existingUser);
            return existingUser;
        } catch (DataIntegrityViolationException ex) {
            logUpdateUserByIdFailure(existingUser, ex);
            throw ex;
        }
    }

    private void logUpdateUserByIdSuccess(User user) {
        logger.info("User with ID {} successfully update.", user.getId());
        auditLogService.log(
                "Update User",
                "ID " + user.getId(),
                SUCCESS);
    }

    private void logUpdateUserByIdFailure(User user, Exception ex) {
        logger.error("User with ID {} not update: {} ", user.getId(), ex.getMessage());
        auditLogService.log(
                "Update User",
                "ID " + user.getId(),
                FAILURE);
    }

    @Transactional
    public void changePassword(Long userId, String newPassword) {
        User user = findById(userId);

        try {
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            logChangeUserPasswordSuccess(user);
        } catch (Exception ex) {
            logChangeUserPasswordFailure(user, ex);
            throw ex;
        }
    }

    private void logChangeUserPasswordSuccess(User user) {
        logger.info("User with ID {} successfully update password.", user.getId());
        auditLogService.log(
                "Update Password",
                "ID " + user.getId(),
                SUCCESS);
    }

    private void logChangeUserPasswordFailure(User user, Exception ex) {
        logger.error("User with ID {} not update password: {} ", user.getId(), ex.getMessage());
        auditLogService.log(
                "Update Password",
                "ID " + user.getId(),
                FAILURE);
    }

}
