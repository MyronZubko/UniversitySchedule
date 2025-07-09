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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.CourseRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.StudentRepository;

import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public Course findById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Course with ID " + id + " not found"));
    }

    public Course findByIdWithTeacher(Long id) {
        return courseRepository.findByIdWithTeachers(id)
                .orElseThrow(() -> new EntityNotFoundException("Course with ID " + id + " not found"));
    }

    public Course getReferenceById(Long courseId) {
        return courseRepository.getReferenceById(courseId);
    }

    public Course findByCourseName(String courseName) {
        return courseRepository.findByCourseName(courseName)
                .orElseThrow(() -> new EntityNotFoundException("Course with Name " + courseName + " not found"));
    }

    public boolean existsById(Long id) {
        return courseRepository.existsById(id);
    }

    public boolean existsByCourseName(String courseName) {
        return courseRepository.existsByCourseName(courseName);
    }

    public boolean isStudentEnrolledInCourse(Long courseId, Long studentId) {
        return courseRepository.existsByIdAndStudentsId(courseId, studentId);
    }


    @Secured({"ROLE_ADMIN", "ROLE_STAFF"})
    public Course createCourse(Course course) {

        try {
            Course addedCourse = courseRepository.save(course);
            logger.info("Course {} successfully added with description: {}", addedCourse.getCourseName(),
                    addedCourse.getCourseDescription());
            auditLogService.log("CREATE", "Course");
            return addedCourse;
        } catch (DataIntegrityViolationException ex) {
            logger.warn("Failed to add course: {}. Error: {}", course.getCourseName(), ex.getMessage());
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteCourseById(Long courseId) {

        try {
            courseRepository.deleteById(courseId);
            logger.info("Course with ID {} successfully deleted.", courseId);
            auditLogService.log("DELETE", "Course");
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("Course with ID " + courseId + " not found", ex);
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to delete course '{}': {}", courseId, ex.getMessage());
            throw ex;
        }
    }

    @Transactional
    @Secured({"ROLE_ADMIN", "ROLE_STAFF"})
    public Course updateCourse(Long id, Course updateCourse) {
        Course existing = courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Course with ID " + id + " not found"));
        existing.setCourseName(updateCourse.getCourseName());
        existing.setCourseDescription(updateCourse.getCourseDescription());
        existing.setDepartment(updateCourse.getDepartment());

        Set<Long> newTeachersIds = updateCourse.getTeacherInstructor().stream()
                .map(Teacher::getId)
                .collect(Collectors.toSet());

        for (Long teacherId : newTeachersIds) {
            Teacher teacher = teacherService.getReferenceById(teacherId);

            if (!existing.getTeacherInstructor().contains(teacher)) {
                existing.getTeacherInstructor().add(teacher);
                teacher.getCourses().add(existing);
            }
        }

        Iterator<Teacher> iterator = existing.getTeacherInstructor().iterator();
        while (iterator.hasNext()) {
            Teacher teacher = iterator.next();
            if (!newTeachersIds.contains(teacher.getId())) {
                teacher.getCourses().remove(existing);
                iterator.remove();
            }
        }

        auditLogService.log("UPDATE", "Course");
        courseRepository.save(existing);
        return existing;
    }

    @Transactional
    public void addStudentToCourse(Long studentId, Long courseId) {

        if (isStudentEnrolledInCourse(studentId, courseId)) {
            logger.warn("Student {} is already enrolled in course {}", studentId, courseId);
            return;
        }
        Student student = studentRepository.getReferenceById(studentId);

        courseRepository.findById(courseId)
                .ifPresent(course -> {
                    course.addStudent(student);
                    logger.info("Student {} successfully enrolled in course {}", studentId, courseId);
                });

    }

    @Transactional
    @Secured({"ROLE_ADMIN", "ROLE_STAFF"})
    public void removeStudentFromCourse(Long studentId, Long courseId) {

        Student student = studentRepository.getReferenceById(studentId);

        Course course = courseRepository.findById(courseId).
                orElseThrow(() -> new EntityNotFoundException("Course with ID " + courseId + " not found."));

        if (isStudentEnrolledInCourse(courseId, studentId)) {
            try {
                course.removeStudent(student);
                logger.info("Student with ID {} removed from course with ID {}", studentId, courseId);
            } catch (DataIntegrityViolationException ex) {
                logger.error("Failed to remove student with ID {} from course with ID {}: {}",
                        studentId, courseId, ex.getMessage());
                throw ex;
            }
        } else {
            logger.warn("Student with ID {} is not enrolled in course with ID {}", studentId, courseId);
            return;
        }
    }

    public List<Course> findCoursesByStudentsId(Long studentId) {
        return courseRepository.findByStudentsId(studentId);
    }

    public List<Course> findCoursesByTeacherInstructorId(Long teacherId) {
        return courseRepository.findByTeacherInstructorId(teacherId);
    }

    @Transactional
    @Secured({"ROLE_ADMIN", "ROLE_STAFF"})
    public CourseFormDto convertAndSaveCourse(CourseFormDto dto) {
        Department department = departmentService.getReferenceById(dto.departmentId());

        Course course = courseMapper.toEntity(dto, department);
        Course savedCourse = createCourse(course);
        return courseMapper.toFormDto(savedCourse);

    }

}