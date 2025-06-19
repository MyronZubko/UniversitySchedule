package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;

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

    public AdminService (AuditLogService auditLogService,
                           StudentService studentService,
                           GroupService groupService,
                           DepartmentService departmentService,
                           TeacherService teacherService,
                           CourseService courseService,
                           RoomService roomService,
                           ScheduleService scheduleService) {
        this.auditLogService = auditLogService;
        this.studentService = studentService;
        this.groupService = groupService;
        this.departmentService = departmentService;
        this.teacherService = teacherService;
        this.courseService = courseService;
        this.roomService = roomService;
        this.scheduleService = scheduleService;
    }

    public Page<AuditDto> getHistory(Pageable pageable){
        return auditLogService.getHistory(pageable);
    }

    public List<Group> findAllGroups(){
        return groupService.findAllGroups();
    }

    public Student registerStudent(StudentFormDto dto){
        return studentService.registerStudent(dto);
    }

    public Student createStudent(Student student){
        return studentService.createStudent(student);
    }

    public List<Department> findAllDepartmentAsList(){
        return departmentService.findAllDepartmentAsList();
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

   public List<Teacher> findAllTeachersAsList(){
        return teacherService.findAllTeachersAsList();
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

   public List<Course> findAllCourses(){
        return courseService.findAll();
   }

   public List<Room> findAllRoomsAsList(){
        return roomService.findAllRoomsAsList();
   }

   public Schedule registerSchedule(ScheduleFormDto dto){
        return scheduleService.registerSchedule(dto);
   }

   public Schedule createSchedule(Schedule schedule){
        return scheduleService.createSchedule(schedule);
   }

}
