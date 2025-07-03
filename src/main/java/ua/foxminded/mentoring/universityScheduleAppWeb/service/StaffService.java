package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.AuditDto;
@Service
public class StaffService {

    private final AuditLogService auditLogService;

    private CourseService courseService;

    public StaffService(AuditLogService auditLogService,
                        CourseService courseService) {
        this.auditLogService = auditLogService;
        this.courseService = courseService;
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
}
