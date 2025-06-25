package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.*;

import java.util.List;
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

    public AdminService (AuditLogService auditLogService,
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
                         RoomMapper roomMapper) {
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
    }

    public Page<AuditDto> getHistory(Pageable pageable){
        return auditLogService.getHistory(pageable);
    }


    public Page<GroupViewDto> findAllGroups(Pageable pageable){
        return groupMapper.toDtoPage(groupService.findAllGroups(pageable));
    }

    public Student registerStudent(StudentFormDto dto){
        return studentService.registerStudent(dto);
    }

    public Student createStudent(Student student){
        return studentService.createStudent(student);
    }


    public Page<DepartmentViewDto> findAllDepartments(Pageable pageable){
        return departmentMapper.toDtoPage(departmentService.findAllDepartment(pageable));
    }

    public Teacher registerTeacher(TeacherFormDto dto){
        return teacherService.registerTeacher(dto);
    }

    public Teacher createTeacher(Teacher teacher){
        return teacherService.createTeacher(teacher);
    }

   public Course createCourse(Course course){
        return courseService.createCourse(course);
   }

   public Course registerCourse(CourseFormDto dto){
        return courseService.registerCourse(dto);
   }

   public Department createDepartment(Department department){
        return departmentService.createDepartment(department);
   }

   public Department registerDepartment(DepartmentFormDto dto){
        return departmentService.registerDepartment(dto);
   }

   public Page<TeacherViewDto> findAllTeachers(Pageable pageable){
        return teacherMapper.toDtoPage(teacherService.findAllTeacher(pageable));
   }

   public Group createGroup(Group group){
        return groupService.createGroup(group);
   }

   public Group registerGroup(GroupFormDto dto){
        return groupService.registerGroup(dto);
   }

   public Room createRoom (Room room){
        return roomService.createRoom(room);
   }

   public Room registerRoom(RoomFormDto dto){
        return roomService.registerRoom(dto);
   }

   public Page<CourseViewDto> findAllCourses(Pageable pageable){
        return courseMapper.toDtoPage(courseService.findAll(pageable));
   }

   public Page<RoomViewDto> findAllRooms(Pageable pageable){
        return roomMapper.toDtoPage(roomService.findAllRooms(pageable));
   }

   public Schedule registerSchedule(ScheduleFormDto dto){
        return scheduleService.registerSchedule(dto);
   }

   public Schedule createSchedule(Schedule schedule){
        return scheduleService.createSchedule(schedule);
   }

}
