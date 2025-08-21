package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Schedule;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.exception.StudentNotFoundException;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.StudentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.StudentRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.security.PasswordGenerator;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final StudentMapper studentMapper;
    private final GroupService groupService;
    private final CourseMapper courseMapper;
    private final PasswordGenerator passwordGenerator;

    private final EmailService emailService;
    private final AuditLogService auditLogService;
    private final ScheduleSpecifications scheduleSpecifications;

    public StudentService(StudentRepository studentRepository,
                          RoleService roleService, PasswordEncoder passwordEncoder,
                          StudentMapper studentMapper, GroupService groupService,
                          AuditLogService auditLogService, CourseMapper courseMapper,
                          PasswordGenerator passwordGenerator, EmailService emailService,
                          ScheduleSpecifications scheduleSpecifications) {
        this.studentRepository = studentRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
        this.studentMapper = studentMapper;
        this.groupService = groupService;
        this.auditLogService = auditLogService;
        this.courseMapper = courseMapper;
        this.passwordGenerator = passwordGenerator;
        this.emailService = emailService;
        this.scheduleSpecifications = scheduleSpecifications;

    }


    public Student findById(Long id) {
        return studentRepository.findById(id).
                orElseThrow(() -> new StudentNotFoundException("Student with ID " + id + " not found"));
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
        Student savedStudent = studentRepository.save(student);

        auditLogService.logSuccess("Student",savedStudent.getId().toString(), "create");
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void createStudentSentEmail(StudentFormWithEmailDto dto) {
        String generatedPassword = passwordGenerator.generate();

        Student student = prepareStudentWithEmail(dto, generatedPassword);
        Student savedStudent = studentRepository.save(student);

        emailService.sendPasswordEmail(dto.email(), generatedPassword);
        auditLogService.logSuccess("Student",savedStudent.getId().toString(), "create");
    }

    @Transactional
    public void registryStudent(StudentRegistrationDto dto){
        Student student = prepareRegistryStudent(dto);
        studentRepository.save(student);
    }

    @Transactional
    @Secured({"ROLE_ADMIN","ROLE_STAFF"})
    public void updateStudent(Long id, StudentUpdateDto dto) {
        Student existing = findById(id);
        Group group = groupService.getReferenceById(dto.groupId());
        existing.setFirstName(dto.firstName());
        existing.setLastName(dto.lastName());
        existing.setGroup(group);

        auditLogService.logSuccess("Student", id.toString(),"update");
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteById(Long id) {
        studentRepository.deleteById(id);

        auditLogService.logSuccess("Student",id.toString(), "delete");
    }

    @Transactional
    @Secured("ROLE_STAFF")
    public void addStudentToGroup(Long studentId, Long groupId) {
        Group group = groupService.getReferenceById(groupId);

        Student student = findById(studentId);

        student.setGroup(group);

        auditLogService.log("Add student to group", "Student ID " + studentId
                + ", Group ID " + groupId, "Success");
    }

    @Transactional
    @Secured("ROLE_STAFF")
    public void removeStudentFromGroup(Long studentId) {

        Student student = findById(studentId);
        Long groupId = student.getGroup() != null ? student.getGroup().getId() : null;
        student.setGroup(null);
        auditLogService.log("Remove student from group", "Student ID " + studentId
                + ", Group ID " + groupId, "Success");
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
    private Student prepareStudentWithEmail(StudentFormWithEmailDto dto, String generatedPassword) {
        Group group = null;
        if (dto.groupId() != null) {
            group = groupService.getReferenceById(dto.groupId());
        }

        Student student = studentMapper.toEntity(dto, group);
        student.setPassword(passwordEncoder.encode(generatedPassword));

        Role studentRole = roleService.getByName("STUDENT");
        student.setRoles(Set.of(studentRole));

        return student;
    }

    private Student prepareRegistryStudent(StudentRegistrationDto dto) {
        validatePasswords(dto);

        Student student = studentMapper.toEntity(dto, null);

        Role studentRole = roleService.getByName("STUDENT");
        student.setRoles(Set.of(studentRole));
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        return student;
    }

    private void validatePasswords(StudentRegistrationDto dto) {
        if (!dto.password().equals(dto.matchingPassword())){
            throw new IllegalArgumentException("Passwords do not match");
        }
    }


}
