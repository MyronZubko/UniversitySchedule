package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseManualMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.DepartmentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.TeacherMapper;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StaffService {

    private final AuditLogService auditLogService;

    private CourseService courseService;

    private DepartmentMapper departmentMapper;
    private DepartmentService departmentService;

    private CourseMapper courseMapper;

    private TeacherService teacherService;
    private TeacherMapper teacherMapper;

    private CourseManualMapper courseManualMapper;

    public StaffService(AuditLogService auditLogService,
                        CourseService courseService,
                        DepartmentMapper departmentMapper,
                        DepartmentService departmentService,
                        CourseMapper courseMapper,
                        TeacherService teacherService,
                        TeacherMapper teacherMapper,
                        CourseManualMapper courseManualMapper) {
        this.auditLogService = auditLogService;
        this.courseService = courseService;
        this.departmentMapper = departmentMapper;
        this.departmentService = departmentService;
        this.courseMapper = courseMapper;
        this.teacherService = teacherService;
        this.teacherMapper = teacherMapper;
        this.courseManualMapper = courseManualMapper;
    }

    public Page<AuditDto> getHistory(Pageable pageable) {
        return auditLogService.getHistory(pageable);
    }

    public void addStudentToCourse(Long studentId, Long courseId){
        courseService.addStudentToCourse(studentId, courseId);
    }

    public void removeStudentFromCourse(Long studentId, Long courseId){
        courseService.removeStudentFromCourse(studentId, courseId);
    }

    public Page<DepartmentViewDto> findAllDepartments(Pageable pageable) {
        return departmentMapper.toDtoPage(departmentService.findAllDepartment(pageable));
    }

    public CourseFormDto registerNewCourse(CourseFormDto dto) {
        return courseService.convertAndSaveCourse(dto);
    }

    public CourseUpdateDto findCourseByIdUpdate(Long id){
        Course course = courseService.findByIdWithTeacher(id);
        return courseMapper.toUpdateDto(course);
    }


    public Page<TeacherViewDto> findAllTeachers(Pageable pageable) {
        return teacherMapper.toDtoPage(teacherService.findAllTeacher(pageable));
    }

    public CourseUpdateDto updateCourseById(Long id, CourseUpdateDto dto){
        Department department = departmentService.getReferenceById(dto.departmentId());
        Course course = courseMapper.updateDtoToEntity(dto, department);
        Set<Long> newTeacherIds = toSetTeacherIds(dto);
        Course updateCourse = courseService.updateCourse(id, course, newTeacherIds);
        return courseMapper.toUpdateDto(updateCourse);
    }

    public Set<Long> toSetTeacherIds (CourseUpdateDto dto){
        Set<Long> newTeachersIds = dto.teacherInstructorId().stream()
                .collect(Collectors.toSet());
        return newTeachersIds;
    }


}
