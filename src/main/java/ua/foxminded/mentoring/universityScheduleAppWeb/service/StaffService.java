package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.DepartmentMapper;

@Service
public class StaffService {

    private final AuditLogService auditLogService;

    private CourseService courseService;

    private DepartmentMapper departmentMapper;
    private DepartmentService departmentService;

    public StaffService(AuditLogService auditLogService,
                        CourseService courseService,
                        DepartmentMapper departmentMapper,
                        DepartmentService departmentService) {
        this.auditLogService = auditLogService;
        this.courseService = courseService;
        this.departmentMapper = departmentMapper;
        this.departmentService = departmentService;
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
}
