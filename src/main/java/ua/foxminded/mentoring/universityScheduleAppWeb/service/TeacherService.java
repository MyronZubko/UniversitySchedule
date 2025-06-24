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
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.TeacherMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.TeacherRepository;

import java.util.List;
import java.util.Set;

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
        if (!teacherRepository.existsById(teacherId)) {
            throw new EntityNotFoundException("Teacher with ID " + teacherId + " not found");
        }
        return teacherRepository.getReferenceById(teacherId);
    }

    public Teacher findByFirstNameAndLastName(String firstName, String lastName) {
        return teacherRepository.findByFirstNameAndLastName(firstName, lastName)
                .orElseThrow(() -> new EntityNotFoundException("Teacher with Name " + firstName + lastName + "not found"));
    }

    public Page<Teacher> findAllTeacher(Pageable pageable) {

        return teacherRepository.findAll(pageable);
    }
    public List<Teacher> findAllTeachersAsList(){
        return teacherRepository.findAll();
    }

    public List<Teacher> findByCoursesId(Long courseId) {
        return teacherRepository.findByCoursesId(courseId);
    }

    public List<Teacher> findByCoursesCourseName(String courseName) {
        return teacherRepository.findByCoursesCourseName(courseName);
    }

    public List<Teacher> findByDepartmentId(Long departmentId) {
        return teacherRepository.findByDepartmentId(departmentId);
    }

    public List<Teacher> findByDepartmentDepartmentName(String departmentName) {
        return teacherRepository.findByDepartmentDepartmentName(departmentName);
    }

    public boolean existsByTeacherName(String firstName, String lastName) {
        return teacherRepository.existsByFirstNameAndLastName(firstName, lastName);
    }

    public boolean existsByTeacherId(Long id) {
        return teacherRepository.existsById(id);
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteById(Long id) {

        try {
            teacherRepository.deleteById(id);
            logger.info("Teacher with ID {} successfully deleted.", id);
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("Teacher with ID " + id + " not found");
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to delete teacher with ID '{}': {} ", id, ex.getMessage());
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public Teacher createTeacher(Teacher teacher) {

        Role studentRole = roleService.getByName("TEACHER");
        teacher.setRoles(Set.of(studentRole));
        teacher.setPassword(passwordEncoder.encode(teacher.getPassword()));
        try {
            Teacher savedTeacher = teacherRepository.save(teacher);
            logger.info("Teacher with username {} successfully create.", savedTeacher.getUserName());
            auditLogService.log("CREATE", "Teacher");
            return savedTeacher;
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to create Teacher '{}': {}", teacher.getUserName(), ex.getMessage());
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public Teacher updateTeacher(Long id, Teacher updatedTeacher) {
        Teacher existing = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher with ID " + id + " not found"));

        existing.setFirstName(updatedTeacher.getFirstName());
        existing.setLastName(updatedTeacher.getLastName());
        existing.setDepartment(updatedTeacher.getDepartment());
        existing.setCourses(updatedTeacher.getCourses());
        existing.setUserName(updatedTeacher.getUserName());

        return existing;

    }

    public Teacher registerTeacher(TeacherFormDto dto){

        Department department = departmentService.getReferenceById(dto.departmentId());

        String encodedPassword = passwordEncoder.encode(dto.password());

        TeacherFormDto secureDto = new TeacherFormDto(
                dto.firstName(),
                dto.lastName(),
                dto.departmentId(),
                dto.userName(),
                encodedPassword
        );
       return teacherMapper.toEntity(secureDto, department);
    }


}
