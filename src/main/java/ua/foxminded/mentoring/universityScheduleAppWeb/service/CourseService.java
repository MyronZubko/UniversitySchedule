package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.exception.CourseNotFoundException;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.CourseRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.StudentRepository;

import java.util.Set;
import java.util.stream.Collectors;

import static org.springframework.util.StringUtils.capitalize;
import static ua.foxminded.mentoring.universityScheduleAppWeb.service.AuditLogService.getPastTense;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final DepartmentService departmentService;
    private final CourseMapper courseMapper;
    private final TeacherService teacherService;
    private final AuditLogService auditLogService;

    private static final Logger logger = LoggerFactory.getLogger(CourseService.class);

    public CourseService(CourseRepository courseRepository,
                         StudentRepository studentRepository,
                         DepartmentService departmentService,
                         CourseMapper courseMapper,
                         AuditLogService auditLogService,
                         TeacherService teacherService) {

        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.departmentService = departmentService;
        this.courseMapper = courseMapper;
        this.auditLogService = auditLogService;
        this.teacherService = teacherService;
    }


    public Page<Course> findAll(Pageable pageable) {
        return courseRepository.findAll(pageable);
    }

    public Page<CourseViewDto> findAllCoursesDtos(Pageable pageable){
        return courseMapper.toDtoPage(findAll(pageable));
    }

    public Course findById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course with ID " + id + " not found"));
    }

    public Course findByIdWithTeacher(Long id) {
        return courseRepository.findByIdWithTeachers(id)
                .orElseThrow(() -> new CourseNotFoundException("Course with ID " + id + " not found"));
    }

    public CourseUpdateDto findCourseUpdateDtoById(Long courseId){
        return courseMapper.toUpdateDto(findByIdWithTeacher(courseId));
    }

    public CourseFormDto findCourseFormDtoById(Long id){
        return courseMapper.toFormDto(findByIdWithTeacher(id));
    }

    public Course getReferenceById(Long courseId) {
        return courseRepository.getReferenceById(courseId);
    }


    private boolean isStudentEnrolledInCourse(Long courseId, Long studentId) {
        return courseRepository.existsByIdAndStudentsId(courseId, studentId);
    }


    @Transactional
    @Secured({"ROLE_ADMIN", "ROLE_STAFF"})
    public void createCourse(CourseFormDto dto) {
        Course course = prepareCourse(dto);

        try {
            Course addedCourse = courseRepository.save(course);
            logSuccess(addedCourse.getId(), "create");
        } catch (DataIntegrityViolationException ex) {
            logFailure(dto.courseName(), "create", ex);
            throw ex;
        }
    }

    private Course prepareCourse(CourseFormDto dto){
        Department department = departmentService.getReferenceById(dto.departmentId());
        return  courseMapper.toEntity(dto, department);
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteCourseById(Long id) {

        try {
            courseRepository.deleteById(id);
            logSuccess(id, "delete");
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("Course with ID " + id + " not found", ex);
        } catch (DataIntegrityViolationException ex) {
            logFailure(id.toString(), "delete", ex);
            throw ex;
        }
    }

    @Transactional
    @Secured({"ROLE_ADMIN", "ROLE_STAFF"})
    public void updateCourseDescription(Long id, CourseUpdateDto dto) {
        Course existing = findById(id);
        Department department = departmentService.getReferenceById(dto.departmentId());

        existing.setCourseName(dto.courseName());
        existing.setCourseDescription(dto.courseDescription());
        existing.setDepartment(department);

        try {
            courseRepository.save(existing);
            logSuccess(id, "update");
        } catch (DataIntegrityViolationException ex){
            logFailure(id.toString(), "update", ex);
            throw ex;
        }
    }

    @Transactional
    @Secured({"ROLE_STAFF", "ROLE_ADMIN"})
    public void updateTeachersInCourse(Long courseId, Set<Long> teachersInstructorIds) {

        Course updateCourse = findById(courseId);

        Set<Teacher> teacherInstructor = getTeachers(teachersInstructorIds);

        updateCourse.setTeacherInstructor(teacherInstructor);

       try {
           courseRepository.save(updateCourse);
           logSuccess(courseId, "update");
       } catch (DataIntegrityViolationException ex){
           logFailure(courseId.toString(), "update", ex);
           throw ex;
       }
    }

    private Set<Teacher> getTeachers(Set<Long> teachersInstructorIds) {
         return teachersInstructorIds.stream()
                .map(teacherService::getReferenceById)
                .collect(Collectors.toSet());

    }


    @Transactional
    public void addStudentToCourse(Long studentId, Long courseId) {

        if (isStudentEnrolledInCourse(studentId, courseId)) {
            logger.warn("Student {} is already enrolled in course {}", studentId, courseId);
            auditLogService.log("Student add to course", "Student ID " + studentId
                    + ", Course ID " + courseId, "Student is already enrolled in course");
            return;
        }
        Student student = studentRepository.getReferenceById(studentId);

        courseRepository.findById(courseId)
                .ifPresent(course -> {
                    course.addStudent(student);
                    logStudentCourseAction(studentId, courseId, "enroll", true );
                });

    }

    @Transactional
    @Secured({"ROLE_ADMIN", "ROLE_STAFF"})
    public void removeStudentFromCourse(Long studentId, Long courseId) {

        Student student = studentRepository.getReferenceById(studentId);

        Course course = findById(courseId);

        if (isStudentEnrolledInCourse(courseId, studentId)) {
            try {
                course.removeStudent(student);
                logStudentCourseAction(studentId, courseId, "remove", true);
            } catch (DataIntegrityViolationException ex) {
                logStudentCourseAction(studentId, courseId, "remove", false);
                throw ex;
            }
        } else {
            logger.warn("Student with ID {} is not enrolled in course with ID {}", studentId, courseId);
            auditLogService.log("Remove student from course", "Student ID " + studentId
                    + ", Course ID " + courseId, "Student  is not enrolled in course");
            return;
        }
    }


    private void logStudentCourseAction(Long studentId, Long courseId, String action, boolean success){
        String status = success ? "Successfully" : "Failed to";
        String actionPast = getPastTense(action);

        if (success) {
            logger.info("Student with ID {} successfully {} course with ID {}", studentId, actionPast, courseId);
        } else {
            logger.error("Failed to {} student {} in course {}", action, studentId, courseId);
        }

        auditLogService.log(
                capitalize(action) + " Student",
                "Student ID " + studentId + ", Course ID " + courseId,
                status + " " + actionPast + " course");
    }


    private void logSuccess(Long id, String action) {
        logger.info("Course with ID {} successfully {}.", id, getPastTense(action));
        auditLogService.log(
                capitalize(action) + " Course",
                "Course ID " + id,
                "Successfully " + getPastTense(action));
    }

    private void logFailure(String identifier, String action, Exception ex) {
        logger.error("Failed to {} Course with ID {}: {} ", action, identifier, ex.getMessage());
        auditLogService.log(
                capitalize(action) + " Course",
                "Course ID " + identifier,
                "Failure " + getPastTense(action));

    }



}