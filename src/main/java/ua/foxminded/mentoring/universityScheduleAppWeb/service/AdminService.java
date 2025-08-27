package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.LessonSlot;

import java.util.Set;

@Service
public class AdminService {

    private final AuditLogService auditLogService;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final GroupService groupService;
    private final DepartmentService departmentService;
    private final CourseService courseService;
    private final RoomService roomService;
    private final ScheduleService scheduleService;

    private final RoleService roleService;

    private final UserService userService;
    private final LessonSlotService lessonSlotService;

    public AdminService(AuditLogService auditLogService,
                        StudentService studentService,
                        GroupService groupService,
                        DepartmentService departmentService,
                        TeacherService teacherService,
                        CourseService courseService,
                        RoomService roomService,
                        ScheduleService scheduleService,
                        RoleService roleService,
                        UserService userService,
                        LessonSlotService lessonSlotService) {
        this.auditLogService = auditLogService;
        this.studentService = studentService;
        this.groupService = groupService;
        this.departmentService = departmentService;
        this.teacherService = teacherService;
        this.courseService = courseService;
        this.roomService = roomService;
        this.scheduleService = scheduleService;
        this.roleService = roleService;
        this.userService = userService;
        this.lessonSlotService = lessonSlotService;
    }

    public Page<AuditDto> getHistory(Pageable pageable) {
        return auditLogService.getHistory(pageable);
    }

    public Page<GroupViewDto> findAllGroupDtos(Pageable pageable) {
        return groupService.findAllGroupDtos(pageable);
    }

    public void createNewStudent(StudentFormDto dto) {
        studentService.createStudent(dto);
    }

    public void createNewStudentWithEmail(StudentFormWithEmailDto dto) {
        studentService.createStudentSentEmail(dto);
    }

    public Page<DepartmentViewDto> findAllDepartmentDtos(Pageable pageable) {
        return departmentService.findAllDepartmentDtos(pageable);
    }

    public void createNewTeacher(TeacherFormDto dto) {
        teacherService.createTeacher(dto);
    }

    public void createNewCourse(CourseFormDto dto) {
        courseService.createCourse(dto);
    }

    public void createNewDepartment(DepartmentFormDto dto) {
        departmentService.createDepartment(dto);
    }

    public Page<TeacherViewDto> findAllTeacherDtos(Pageable pageable) {
        return teacherService.findAllTeachersDto(pageable);
    }

    public void createNewGroup(GroupFormDto dto) {
        groupService.createGroup(dto);

    }
    public Page<TeacherViewDto> findAllTeacherDtosWithoutGroup(Pageable pageable){
        return teacherService.findAllTeacherDtosWithoutGroup(pageable);
    }

    public void createNewRoom(RoomFormDto dto) {
        roomService.createRoom(dto);
    }

    public Page<CourseViewDto> findAllCourseDto(Pageable pageable) {
        return courseService.findAllCoursesDtos(pageable);
    }

    public void deleteCourseById(Long id) {
        courseService.deleteCourseById(id);
    }

    public CourseFormDto findCourseFormDtoById(Long id) {
        return courseService.findCourseFormDtoById(id);
    }

    public CourseUpdateDto findCourseUpdateDtoById(Long id) {
        return courseService.findCourseUpdateDtoById(id);
    }

    public void updateCourseDescriptionById(Long id, CourseUpdateDto dto) {
        courseService.updateCourseDescription(id, dto);
    }

    public void updateTeachersInCourse(Long courseId, Set<Long> teachersInstructorIds) {
        courseService.updateTeachersInCourse(courseId, teachersInstructorIds);
    }


    public Page<RoomViewDto> findAllRoomDtos(Pageable pageable) {
        return roomService.findAllRoomDtos(pageable);
    }

    public void createNewSchedule(ScheduleFormDto dto) {
        scheduleService.createSchedule(dto);
    }

    public Page<RoleFormDto> findAllRoleDtos(Pageable pageable) {
        return roleService.findAllRolesDtos(pageable);
    }

    public void createNewUser(UserCreateDto dto) {
        userService.createUser(dto);
    }

    public void deleteGroupById(Long courseId) {
        groupService.deleteGroup(courseId);
    }

    public StudentViewDto findStudentViewDtoById(Long studentId){
        return studentService.findStudentViewDtoById(studentId);
    }

    public void deleteStudentById(Long studentId) {
        studentService.deleteById(studentId);
    }

    public Page<LessonSlotViewDto> findAllLessonSlotDtos(Pageable pageable){
        return lessonSlotService.findAllLessonSlotDtos(pageable);
    }

    public void createLessonSlot(LessonSlotFormDto dto){
        lessonSlotService.createLessonSlot(dto);
    }

    public void deleteLessonSlot(Long id){
        lessonSlotService.deleteLessonSlot(id);
    }

}
