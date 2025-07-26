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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.StudentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.StudentRepository;

import java.util.List;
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
                        + firstName + lastName + "not found"));
    }

    public Page<Student> findAllStudent(Pageable pageable) {
        return studentRepository.findAll(pageable);
    }
    public Page<StudentViewDto> findAllStudentsViewDto(Pageable pageable){
        return studentRepository.findAll(pageable)
                .map(studentMapper::toDto);
    }
    public StudentViewDto findStudentViewById(Long studentId){
      return studentMapper.toDto(findById(studentId));
    }
    public Page<Student> findAllStudentBuGroup(Long groupId, Pageable pageable){
        return studentRepository.findAllByGroup(groupId, pageable);
    }
    public List<Student> findByCoursesId(Long courseId) {
        return studentRepository.findByCoursesId(courseId);
    }

    public Page<CourseViewDto> findAllCoursesByStudentId(Long studentId, Pageable pageable){
        return courseMapper.toDtoPage(studentRepository.findCoursesByStudentId(studentId, pageable));
    }

    public List<Student> findByCoursesCourseName(String courseName) {
        return studentRepository.findByCoursesCourseName(courseName);
    }
    public boolean existsByStudentName(String firstName, String lastName) {
        return studentRepository.existsByFirstNameAndLastName(firstName, lastName);
    }

    public boolean existsByStudentId(Long id) {
        return studentRepository.existsById(id);
    }


    @Secured("ROLE_ADMIN")
    public Student createStudent(Student student) {

        Role studentRole = roleService.getByName("STUDENT");
        student.setRoles(Set.of(studentRole));
        student.setPassword(passwordEncoder.encode(student.getPassword()));

        try {
            Student savedStudent = studentRepository.save(student);
            logger.info("Student [{}] successfully created.", student.getUserName());
            auditLogService.log("Create student", "Student: "+ savedStudent.getUserName(),
                    "Successfully create");
            return savedStudent;
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to create group with Name {} ", student.getUserName());
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public Student updateStudent(Long id, Student updateStudent) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student with ID "
                        + id + " not found"));
        existing.setFirstName(updateStudent.getFirstName());
        existing.setLastName(updateStudent.getLastName());
        existing.setGroup(updateStudent.getGroup());
        existing.setUserName(updateStudent.getUserName());
        return existing;
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteById(Long id) {
        try {
            studentRepository.deleteById(id);
            logger.info("Student with ID {} successfully deleted", id);
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("Student with ID" + id + " not found");
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to delete student with ID '{}': {} ", id, ex.getMessage());
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public StudentViewDto convertAndSaveStudent(StudentFormDto dto){

        Group group = null;
        if (dto.groupId() != null) {
            group = groupService.getReferenceById(dto.groupId());
        }

        Student student = studentMapper.toEntity(dto,group);
        Student savedStudent = createStudent(student);
        return studentMapper.toDto(savedStudent);
    }

    @Transactional
    @Secured("ROLE_STAFF")
    public void addStudentToGroup(Long studentId, Long groupId){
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
    public void removeStudentFromGroup(Long studentId){
        studentRepository.findById(studentId)
                .ifPresent(student -> {
                    Long groupId = student.getGroup() != null ? student.getGroup().getId() : null;
                    student.setGroup(null);
                    logger.info("Student {} successfully remove from group {}", studentId, groupId);
                    auditLogService.log("Remove student from group", "Student ID " + studentId
                            + ", Group ID " + groupId, "Success");
                });
    }





}
