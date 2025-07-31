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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.TeacherMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.TeacherRepository;

import java.util.Set;

import static org.springframework.util.StringUtils.capitalize;

@Service
@Transactional(readOnly = true)
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final DepartmentService departmentService;
    private final TeacherMapper teacherMapper;
    private final AuditLogService auditLogService;

    public TeacherService(TeacherRepository teacherRepository,
                          RoleService roleService,
                          PasswordEncoder passwordEncoder,
                          DepartmentService departmentService,
                          TeacherMapper teacherMapper,
                          AuditLogService auditLogService) {
        this.teacherRepository = teacherRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
        this.departmentService = departmentService;
        this.teacherMapper = teacherMapper;
        this.auditLogService = auditLogService;
    }

    private final Logger logger = LoggerFactory.getLogger(TeacherService.class);


    public Teacher findById(Long id) {
        return teacherRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Teacher with ID " + id + " not found"));
    }
    public Teacher getReferenceById(Long teacherId) {
        return teacherRepository.getReferenceById(teacherId);
    }


    public Teacher findByFirstNameAndLastName(String firstName, String lastName) {
        return teacherRepository.findByFirstNameAndLastName(firstName, lastName)
                .orElseThrow(() -> new EntityNotFoundException("Teacher with Name "
                        + firstName + lastName + "not found"));
    }

    public Page<Teacher> findAllTeacher(Pageable pageable) {
        return teacherRepository.findAll(pageable);
    }

    public Page<TeacherViewDto> findAllTeachersDto(Pageable pageable){
        return findAllTeacher(pageable).map(teacherMapper::toDto);
    }

    public Page<Teacher> findAllTeacherWithoutGroup(Pageable pageable){
        return teacherRepository.findByIdsWithoutGroup(pageable);
    }

    public Page<TeacherViewDto> findAllTeacherDtosWithoutGroup(Pageable pageable){
        return teacherMapper.toDtoPage(findAllTeacherWithoutGroup(pageable));
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void createTeacher(TeacherFormDto dto) {
       Teacher teacher = prepareTeacher(dto);
        try {
            Teacher savedTeacher = teacherRepository.save(teacher);
            logSuccess(savedTeacher.getId(), "create");
        } catch (DataIntegrityViolationException ex) {
            logFailure(dto.userName(), "create", ex);
            throw ex;
        }
    }
    private Teacher prepareTeacher(TeacherFormDto dto){
        Department department = departmentService.getReferenceById(dto.departmentId());
        Teacher teacher = teacherMapper.toEntity(dto, department);
        Role teacherRole = roleService.getByName("TEACHER");
        teacher.setRoles(Set.of(teacherRole));
        teacher.setPassword(passwordEncoder.encode(teacher.getPassword()));
        return teacher;
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteById(Long id) {

        try {
            teacherRepository.deleteById(id);
            logSuccess(id, "delete");
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("Teacher with ID " + id + " not found");
        } catch (DataIntegrityViolationException ex) {
           logFailure(id.toString(), "delete", ex);
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void updateTeacher(Long id, Teacher updatedTeacher) {
        Teacher existing = findById(id);

        existing.setFirstName(updatedTeacher.getFirstName());
        existing.setLastName(updatedTeacher.getLastName());
        existing.setDepartment(updatedTeacher.getDepartment());
        existing.setCourses(updatedTeacher.getCourses());
        existing.setUserName(updatedTeacher.getUserName());

        try{
            teacherRepository.save(existing);
            logSuccess(id, "update");
        } catch (DataIntegrityViolationException ex){
            logFailure(id.toString(), "update", ex);
            throw ex;
        }

    }


    private void logSuccess(Long id, String action) {
        logger.info("Teacher with ID {} successfully {}.", id, action);
        auditLogService.log(
                capitalize(action) + " Teacher",
                "Teacher ID " + id,
                "Successfully " + getPastTense(action));
    }

    private void logFailure(String identifier, String action, Exception ex) {
        logger.error("Failed to {} teacher with ID {}: {} ", action, identifier, ex.getMessage());
        auditLogService.log(
                capitalize(action) + " Teacher",
                "Teacher ID " + identifier,
                "Failure " + getPastTense(action));

    }

    private String getPastTense(String action) {
        return switch (action.toLowerCase()) {
            case "delete" -> "deleted";
            case "update" -> "updated";
            case "create" -> "created";
            default -> action + "ed";
        };
    }


}
