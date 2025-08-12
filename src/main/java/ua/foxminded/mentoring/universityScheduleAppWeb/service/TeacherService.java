package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.exception.TeacherNotFoundException;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.TeacherMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.TeacherRepository;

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
    private final CourseMapper courseMapper;

    public TeacherService(TeacherRepository teacherRepository,
                          RoleService roleService,
                          PasswordEncoder passwordEncoder,
                          DepartmentService departmentService,
                          TeacherMapper teacherMapper,
                          AuditLogService auditLogService,
                          CourseMapper courseMapper) {
        this.teacherRepository = teacherRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
        this.departmentService = departmentService;
        this.teacherMapper = teacherMapper;
        this.auditLogService = auditLogService;
        this.courseMapper = courseMapper;
    }

    public Teacher findById(Long id) {
        return teacherRepository.findById(id).
                orElseThrow(() -> new TeacherNotFoundException("Teacher with ID " + id + " not found"));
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

    public Page<TeacherViewDto> findAllTeachersDto(Pageable pageable) {
        return findAllTeacher(pageable).map(teacherMapper::toDto);
    }

    public Page<Teacher> findAllTeacherWithoutGroup(Pageable pageable) {
        return teacherRepository.findByIdsWithoutGroup(pageable);
    }

    public Page<TeacherViewDto> findAllTeacherDtosWithoutGroup(Pageable pageable) {
        return teacherMapper.toDtoPage(findAllTeacherWithoutGroup(pageable));
    }

    public TeacherViewDto findTeacherViewDtoById(Long teacherId) {
        return teacherMapper.toDto(findById(teacherId));

    }

    public Page<CourseViewDto> findAllCourseDtosByTeacherId(Long studentId, Pageable pageable) {
        return courseMapper.toDtoPage(teacherRepository.findCoursesByTeacherId(studentId, pageable));
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void createTeacher(TeacherFormDto dto) {
        Teacher teacher = prepareTeacher(dto);
        Teacher savedTeacher = teacherRepository.save(teacher);
        auditLogService.logSuccess("Teacher", savedTeacher.getId().toString(), "create");

    }

    private Teacher prepareTeacher(TeacherFormDto dto) {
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
        teacherRepository.deleteById(id);
        auditLogService.logSuccess("Teacher", id.toString(), "delete");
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

        auditLogService.logSuccess("Teacher", id.toString(), "update");
    }

}
