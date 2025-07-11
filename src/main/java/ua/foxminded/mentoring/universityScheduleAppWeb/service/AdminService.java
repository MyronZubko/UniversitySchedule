package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.*;

import java.util.Set;
import java.util.stream.Collectors;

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
    private final GroupMapper groupMapper;
    private final DepartmentMapper departmentMapper;
    private final TeacherMapper teacherMapper;
    private final CourseMapper courseMapper;
    private final RoomMapper roomMapper;
    private final RoleService roleService;
    private final RoleMapper roleMapper;
    private final UserService userService;
    private final UserMapper userMapper;

    private final UserManualMapper userManualMapper;

    public AdminService(AuditLogService auditLogService,
                        StudentService studentService,
                        GroupService groupService,
                        DepartmentService departmentService,
                        TeacherService teacherService,
                        CourseService courseService,
                        RoomService roomService,
                        ScheduleService scheduleService,
                        GroupMapper groupMapper,
                        DepartmentMapper departmentMapper,
                        TeacherMapper teacherMapper,
                        CourseMapper courseMapper,
                        RoomMapper roomMapper,
                        RoleService roleService,
                        RoleMapper roleMapper,
                        UserMapper userMapper,
                        UserService userService,
                        UserManualMapper userManualMapper) {
        this.auditLogService = auditLogService;
        this.studentService = studentService;
        this.groupService = groupService;
        this.departmentService = departmentService;
        this.teacherService = teacherService;
        this.courseService = courseService;
        this.roomService = roomService;
        this.scheduleService = scheduleService;
        this.groupMapper = groupMapper;
        this.departmentMapper = departmentMapper;
        this.teacherMapper = teacherMapper;
        this.courseMapper = courseMapper;
        this.roomMapper = roomMapper;
        this.roleService = roleService;
        this.roleMapper = roleMapper;
        this.userMapper = userMapper;
        this.userService = userService;
        this.userManualMapper = userManualMapper;
    }

    public Page<AuditDto> getHistory(Pageable pageable) {
        return auditLogService.getHistory(pageable);
    }

    public Page<GroupViewDto> findAllGroups(Pageable pageable) {
        return groupMapper.toDtoPage(groupService.findAllGroups(pageable));
    }

    public StudentViewDto registerNewStudent(StudentFormDto dto) {
        return studentService.convertAndSaveStudent(dto);
    }

    public Page<DepartmentViewDto> findAllDepartments(Pageable pageable) {
        return departmentMapper.toDtoPage(departmentService.findAllDepartment(pageable));
    }

    public TeacherViewDto registerNewTeacher(TeacherFormDto dto) {
        return teacherService.convertAndSaveTeacher(dto);
    }

    public CourseFormDto registerNewCourse(CourseFormDto dto) {
        return courseService.convertAndSaveCourse(dto);
    }

    public DepartmentViewDto registerNewDepartment(DepartmentFormDto dto) {
        Department department = departmentMapper.toEntity(dto);
        Department savedDepartment = departmentService.createDepartment(department);
        return departmentMapper.toDto(savedDepartment);
    }

    public Page<TeacherViewDto> findAllTeachers(Pageable pageable) {
        return teacherMapper.toDtoPage(teacherService.findAllTeacher(pageable));
    }

    public GroupViewDto registerNewGroup(GroupFormDto dto) {
        return groupService.convertAndSaveGroup(dto);
    }

    public RoomViewDto registerNewRoom(RoomFormDto dto) {
        Room room = roomMapper.toEntity(dto);
        Room savedRoom = roomService.createRoom(room);
        return roomMapper.toDto(savedRoom);
    }

    public Page<CourseViewDto> findAllCourses(Pageable pageable) {
        return courseMapper.toDtoPage(courseService.findAll(pageable));
    }

    public void deleteCourseById(Long id){
        courseService.deleteCourseById(id);
    }

    public CourseFormDto findCourseById(Long id){
        Course course = courseService.findByIdWithTeacher(id);
        return courseMapper.toFormDto(course);
    }
    public CourseUpdateDto findCourseByIdUpdate(Long id){
        Course course = courseService.findByIdWithTeacher(id);
        return courseMapper.toUpdateDto(course);
    }
    // This method must be refractory
    public CourseUpdateDto updateCourseById(Long id, CourseUpdateDto dto){
        Department department = departmentService.getReferenceById(dto.departmentId());

        Course course = courseMapper.updateDtoToEntity(dto, department);
        Set<Long> newTeacherIds = toSetTeacherIds(dto);
        Course updateCourse = courseService.updateCourse(id, course,newTeacherIds);
        return courseMapper.toUpdateDto(updateCourse);
    }

    public void updateTeachersInCourse (Long courseId, Set<Long> teachersInstructorIds){
        courseService.updateTeachersInCourse(courseId, teachersInstructorIds);
    }
    //This method must be refractory
    private Set<Long> toSetTeacherIds (CourseUpdateDto dto){
        Set<Long> newTeachersIds = dto.teacherInstructorId().stream()
                .collect(Collectors.toSet());
        return newTeachersIds;
    }

    public Page<RoomViewDto> findAllRooms(Pageable pageable) {
        return roomMapper.toDtoPage(roomService.findAllRooms(pageable));
    }

    public ScheduleFormDto registerNewSchedule(ScheduleFormDto dto) {
        return scheduleService.convertAndSaveSchedule(dto);
    }

    public Page<RoleFormDto> findAllRoles(Pageable pageable) {
        return roleMapper.toDtoPage(roleService.findAll(pageable));
    }

    public UserCreateDto registerNewUser(UserCreateDto dto) {
        User user = userManualMapper.toEntity(dto);
        User userSaved = userService.createUser(user);
        return userMapper.toCreateDto(userSaved);
    }
}
