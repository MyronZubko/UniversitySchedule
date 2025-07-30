package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.CourseMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.GroupMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.TeacherMapper;

import java.util.Set;

@Service
public class StaffService {

    private final AuditLogService auditLogService;

    private final CourseService courseService;

    private final CourseMapper courseMapper;

    private final TeacherService teacherService;
    private final TeacherMapper teacherMapper;

    private final GroupService groupService;

    private final StudentService studentService;
    private final GroupMapper groupMapper;


    public StaffService(AuditLogService auditLogService,
                        CourseService courseService,
                        CourseMapper courseMapper,
                        TeacherService teacherService,
                        TeacherMapper teacherMapper,
                        GroupService groupService,
                        StudentService studentService,
                        GroupMapper groupMapper) {
        this.auditLogService = auditLogService;
        this.courseService = courseService;
        this.courseMapper = courseMapper;
        this.teacherService = teacherService;
        this.teacherMapper = teacherMapper;
        this.groupService = groupService;
        this.studentService = studentService;
        this.groupMapper = groupMapper;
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

    public Page<DepartmentViewDto> findAllDepartmentDtos(Pageable pageable) {
        return findAllDepartmentDtos(pageable);
    }

    public void createNewCourse(CourseFormDto dto) {
        courseService.createCourse(dto);
    }

    public CourseUpdateDto findCourseUpdateDtoById(Long courseId){
        return courseService.findCourseUpdateDtoById(courseId);
    }
    public GroupUpdateDto findGroupUpdateDtoById(Long groupId){
        return groupService.findGroupUpdateDtoById(groupId);
    }

    public Page<TeacherViewDto> findAllTeacherDtos(Pageable pageable) {
        return teacherService.findAllTeachersDto(pageable);
    }
    public void updateGroupDescription(Long groupId, GroupUpdateDto dto){
        groupService.updateGroup(groupId, dto);
    }

    public void updateCourseById(Long id, CourseUpdateDto dto){
        courseService.updateCourseDescription(id, dto);
    }

    public void updateTeachersInCourse (Long courseId, Set<Long> teachersInstructorIds){
        courseService.updateTeachersInCourse(courseId, teachersInstructorIds);
    }
    public void createNewGroup(GroupFormDto dto){
        groupService.createGroup(dto);
    }

    public void addStudentToGroup(Long studentId, Long courseId){
        studentService.addStudentToGroup(studentId, courseId);
    }
     public void removeStudentFromCourse(Long studentId){
        studentService.removeStudentFromGroup(studentId);
    }

    public Page<TeacherViewDto> findAllTeacherDtosWithoutGroup(Pageable pageable){
        return teacherService.findAllTeacherDtosWithoutGroup(pageable);
    }
    public void changeAcademicAdvisor(Long groupId, Long teacherId){
        groupService.changeAcademicAdvisor(groupId, teacherId);
    }

    public Page<Student> findAllStudentByGroup(Long groupId, Pageable pageable){
        return studentService.findAllStudentBuGroup(groupId, pageable);
    }



}
