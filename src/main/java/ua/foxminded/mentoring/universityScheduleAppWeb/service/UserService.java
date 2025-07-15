package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    public User findByUsername(String username) {
        return userRepository.findByUserName(username)
                .orElseThrow(() -> new EntityNotFoundException("User with Name " + username + "not found"));
    }

    public Page<User> findAllUser(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public Page<User> findByRole(Role role, Pageable pageable) {
        return userRepository.findByRolesContaining(role, pageable);
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public User createUser(UserCreateDto dto) {

        Set<Role> roles =  getRoles(dto);
        User user = userMapper.toEntity(dto, roles);
        try {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            User userSaved = userRepository.save(user);
            logger.info("User with username {} successfully create.", userSaved.getUserName());
            auditLogService.log("Create user", "ID " + userSaved.getId()
                    + ", Name: " + userSaved.getUserName(), "Success");
            return userSaved;
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to create User '{}': {}", user.getUserName(), ex.getMessage());
            auditLogService.log("Create user", "ID " + user.getId()
                    + ", Name: " + user.getUserName(), "Success");
            throw ex;
        }
    }

    private Set<Role> getRoles (UserCreateDto dto){
        return dto.roles().stream()
                .map(roleName -> roleService.getByName(roleName))
                .collect(Collectors.toSet());
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteById(Long id) {
        try {
            userRepository.deleteById(id);
            logger.info("User with ID {} successfully deleted.", id);
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("User with ID " + id + " not found");
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to delete user with ID '{}': {} ", id, ex.getMessage());
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public User updateUser(Long id, User updatedUser) {
        User existingUser = userRepository.findById(updatedUser.getId())
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + updatedUser.getId() + " not found"));

        existingUser.setUserName(updatedUser.getUserName());
        existingUser.setRoles(updatedUser.getRoles());

        return existingUser;

    }

    @Transactional
    public void changePassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User with ID " + userId + " not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public boolean existsById(Long id) {
        return userRepository.existsById(id);
    }

    public boolean existsByUserName(String userName) {
        return userRepository.existsByUserName(userName);
    }

}
