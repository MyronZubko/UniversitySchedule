package ua.foxminded.mentoring.universityScheduleAppWeb.service;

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

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final DepartmentService departmentService;
    private final CourseMapper courseMapper;
    private final TeacherService teacherService;
    private final AuditLogService auditLogService;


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
        Course addedCourse = courseRepository.save(course);

        auditLogService.logSuccess("Course",addedCourse.getId().toString(), "create");
    }

    private Course prepareCourse(CourseFormDto dto){
        Department department = departmentService.getReferenceById(dto.departmentId());
        return  courseMapper.toEntity(dto, department);
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteCourseById(Long id) {
        courseRepository.deleteById(id);
        auditLogService.logSuccess("Course" ,id.toString(),"delete");
    }

    @Transactional
    @Secured({"ROLE_ADMIN", "ROLE_STAFF"})
    public void updateCourseDescription(Long id, CourseUpdateDto dto) {
        Course existing = findById(id);
        Department department = departmentService.getReferenceById(dto.departmentId());

        existing.setCourseName(dto.courseName());
        existing.setCourseDescription(dto.courseDescription());
        existing.setDepartment(department);

        courseRepository.save(existing);
        auditLogService.logSuccess("Course", id.toString(), "update");

    }

    @Transactional
    @Secured({"ROLE_STAFF", "ROLE_ADMIN"})
    public void updateTeachersInCourse(Long courseId, Set<Long> teachersInstructorIds) {

        Course updateCourse = findById(courseId);

        Set<Teacher> teacherInstructor = getTeachers(teachersInstructorIds);

        updateCourse.setTeacherInstructor(teacherInstructor);

        auditLogService.logSuccess("Course", courseId.toString(), "update");
    }

    private Set<Teacher> getTeachers(Set<Long> teachersInstructorIds) {
         return teachersInstructorIds.stream()
                .map(teacherService::getReferenceById)
                .collect(Collectors.toSet());
    }


    @Transactional
    @Secured({"ROLE_ADMIN", "ROLE_STAFF"})
    public void addStudentToCourse(Long studentId, Long courseId) {

        Student student = studentRepository.getReferenceById(studentId);

        Course course = findById(courseId);
        course.addStudent(student);

        auditLogService.logStudentCourseAction(studentId, courseId, "enroll", true);

    }

    @Transactional
    @Secured({"ROLE_ADMIN", "ROLE_STAFF"})
    public void removeStudentFromCourse(Long studentId, Long courseId) {

        Student student = studentRepository.getReferenceById(studentId);

        Course course = findById(courseId);
        course.removeStudent(student);

        auditLogService.logStudentCourseAction(studentId, courseId,
                "remove", true);
    }

}