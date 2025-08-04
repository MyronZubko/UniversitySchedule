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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.StudentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.StudentRepository;

import java.util.List;
import java.util.Set;

import static org.springframework.util.StringUtils.capitalize;
import static ua.foxminded.mentoring.universityScheduleAppWeb.service.AuditLogService.getPastTense;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final StudentMapper studentMapper;
    private final GroupService groupService;
    private final CourseMapper courseMapper;

    private final AuditLogService auditLogService;

    public StudentService(StudentRepository studentRepository,
                          RoleService roleService, PasswordEncoder passwordEncoder,
                          StudentMapper studentMapper, GroupService groupService,
                          AuditLogService auditLogService, CourseMapper courseMapper) {
        this.studentRepository = studentRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
        this.studentMapper = studentMapper;
        this.groupService = groupService;
        this.auditLogService = auditLogService;
        this.courseMapper = courseMapper;
    }

    private final Logger logger = LoggerFactory.getLogger(StudentService.class);

    public Student findById(Long id) {
        return studentRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Student with ID " + id + " not found"));
    }

    public Student findByFirstNameAndLastName(String firstName, String lastName) {
        return studentRepository.findByFirstNameAndLastName(firstName, lastName)
                .orElseThrow(() -> new EntityNotFoundException("Student with Name "
                        + firstName + lastName + " not found"));
    }

    public Page<Student> findAllStudent(Pageable pageable) {
        return studentRepository.findAll(pageable);
    }

    public Page<StudentViewDto> findAllStudentDtos(Pageable pageable) {
        return studentMapper.toDtoPage(findAllStudent(pageable));
    }

    public StudentViewDto findStudentViewDtoById(Long studentId) {
        return studentMapper.toDto(findById(studentId));

    }

    public Page<Student> findAllStudentByGroup(Long groupId, Pageable pageable) {
        return studentRepository.findAllByGroup(groupId, pageable);
    }
    public Page<Student> findAllStudentByCourse(Long courseId, Pageable pageable){
        return studentRepository.findAllByCourse(courseId, pageable);
    }

    public Page<StudentViewDto> findAllStudentDtosByGroup(Long groupId, Pageable pageable) {
        return studentMapper.toDtoPage(findAllStudentByGroup(groupId, pageable));
    }

    public Page<StudentViewDto> findAllStudentDtosByCourse(Long courseId, Pageable pageable){
        return studentMapper.toDtoPage(findAllStudentByCourse(courseId,pageable));
    }

    public List<Student> findByCoursesId(Long courseId) {
        return studentRepository.findByCoursesId(courseId);
    }

    public Page<CourseViewDto> findAllCourseDtosByStudentId(Long studentId, Pageable pageable) {
        return courseMapper.toDtoPage(studentRepository.findCoursesByStudentId(studentId, pageable));
    }

    public StudentUpdateDto findStudentUpdateDto(Long studentId){
        return studentMapper.toStudentUpdateDto(findById(studentId));
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void createStudent(StudentFormDto dto) {
        Student student = prepareStudent(dto);

        try {
            Student savedStudent = studentRepository.save(student);
            logSuccess(savedStudent.getId(), "create");
        } catch (DataIntegrityViolationException ex) {
            logFailure(student.getUserName(), "create", ex);
            throw ex;
        }
    }

    private Student prepareStudent(StudentFormDto dto) {
        Group group = null;
        if (dto.groupId() != null) {
            group = groupService.getReferenceById(dto.groupId());
        }
        Student student = studentMapper.toEntity(dto, group);

        Role studentRole = roleService.getByName("STUDENT");
        student.setRoles(Set.of(studentRole));
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        return student;
    }


    @Transactional
    @Secured({"ROLE_ADMIN","ROLE_STAFF"})
    public void updateStudent(Long id, StudentUpdateDto dto) {
        Student existing = findById(id);
        Group group = groupService.getReferenceById(dto.groupId());
        existing.setFirstName(dto.firstName());
        existing.setLastName(dto.firstName());
        existing.setGroup(group);
        try {
            studentRepository.save(existing);
            logSuccess(id, "update");
        } catch (DataIntegrityViolationException ex) {
            logFailure(id.toString(), "update", ex);
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteById(Long id) {
        try {
            studentRepository.deleteById(id);
            logSuccess(id, "delete");
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("Student with ID" + id + " not found");
        } catch (DataIntegrityViolationException ex) {
            logFailure(id.toString(), "delete", ex);
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_STAFF")
    public void addStudentToGroup(Long studentId, Long groupId) {
        Group group = groupService.getReferenceById(groupId);

        studentRepository.findById(studentId)
                .ifPresent(student -> {
                    student.setGroup(group);
                    logger.info("Student {} successfully enrolled in group {}", studentId, groupId);
                    auditLogService.log("Add student to group", "Student ID " + studentId
                            + ", Group ID " + groupId, "Success");
                });
    }

    @Transactional
    @Secured("ROLE_STAFF")
    public void removeStudentFromGroup(Long studentId) {
        studentRepository.findById(studentId)
                .ifPresent(student -> {
                    Long groupId = student.getGroup() != null ? student.getGroup().getId() : null;
                    student.setGroup(null);
                    logger.info("Student {} successfully remove from group {}", studentId, groupId);
                    auditLogService.log("Remove student from group", "Student ID " + studentId
                            + ", Group ID " + groupId, "Success");
                });
    }


    private void logSuccess(Long id, String action) {
        logger.info("Student with ID {} successfully {}.", id, action);
        auditLogService.log(
                capitalize(action) + " Student",
                "Student ID " + id,
                "Successfully " + getPastTense(action));
    }

    private void logFailure(String identifier, String action, Exception ex) {
        logger.error("Failed to {} student with ID {}: {} ", action, identifier, ex.getMessage());
        auditLogService.log(
                capitalize(action) + " Student",
                "Student ID " + identifier,
                "Failure " + getPastTense(action));

    }


}
