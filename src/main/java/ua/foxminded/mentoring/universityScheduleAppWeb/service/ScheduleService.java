package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFilterForStudent;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFilterForTeacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.exception.ScheduleNotFoundException;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.ScheduleMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.ScheduleRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final CourseService courseService;
    private final GroupService groupService;
    private final TeacherService teacherService;
    private final AuditLogService auditLogService;
    private final ScheduleMapper scheduleMapper;
    private final RoomService roomService;
    private final LessonSlotService lessonSlotService;
    private final StudentService studentService;

    public ScheduleService(ScheduleRepository scheduleRepository, CourseService courseService,
                           GroupService groupService, TeacherService teacherService, AuditLogService auditLogService,
                           ScheduleMapper scheduleMapper, RoomService roomService,
                           LessonSlotService lessonSlotService, StudentService studentService) {
        this.scheduleRepository = scheduleRepository;
        this.courseService = courseService;
        this.groupService = groupService;
        this.teacherService = teacherService;
        this.auditLogService = auditLogService;
        this.scheduleMapper = scheduleMapper;
        this.roomService = roomService;
        this.lessonSlotService = lessonSlotService;
        this.studentService = studentService;
    }

    public Schedule findById(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new ScheduleNotFoundException("Schedule with ID " + id + " not found."));
    }

 /*   public Page<Schedule> findAllForTeacher(Long teacherId, Pageable pageable) {
        return scheduleRepository.findAllForTeacher(teacherId, pageable);
    }
    public Page<Schedule> findAllForStudent(Long studentId, Pageable pageable){
        Student student = studentService.findById(studentId);
        Long groupId = student.getGroup() != null ? student.getGroup().getId() : null;
        Set<Long> courseIds = student.getCourses().stream()
                .map(Course::getId)
                .collect(Collectors.toSet());

        return scheduleRepository.findAllForStudentThisWeek(groupId, courseIds, pageable);
    }

    public Page<ScheduleViewDto> findAllViewDtosForTeacher(Long teacherId, Pageable pageable){
        return scheduleMapper.toDtoPage(findAllForTeacher(teacherId,pageable));
    }

    public Page<ScheduleViewDto> findAllViewDtosForStudent(Long studentId, Pageable pageable){
        return scheduleMapper.toDtoPage(findAllForStudent(studentId,pageable));
    }*/

    public Page<Schedule> searchSchedule(ScheduleFilterForTeacher filter, Pageable pageable) {
        Specification<Schedule> spec = buildFromFilter(filter);
        return scheduleRepository.findAll(spec, pageable);
    }

    public List<Schedule> findByGroupId(Long groupId) {
        return scheduleRepository.findByGroupId(groupId);
    }

    public List<Schedule> findByDateBetween(LocalDate start, LocalDate end) {
        return scheduleRepository.findByLessonDateBetween(start, end);
    }

    public List<Schedule> findByRoomIdAndDate(Long roomId, LocalDate date) {
        return scheduleRepository.findByRoomIdAndLessonDate(roomId, date);
    }

    public boolean existsByRoomIdAndDate(Long roomId, LocalDate date) {
        return scheduleRepository.existsByRoomIdAndLessonDate(roomId, date);
    }

    @Transactional
    @Secured({"ROLE_STAFF", "ROLE_ADMIN"})
    public void createSchedule(ScheduleFormDto dto) {
        Schedule schedule = prepareSchedule(dto);
        Schedule savedSchedule = scheduleRepository.save(schedule);
        auditLogService.logSuccess("Schedule", savedSchedule.getId().toString(),"create");

    }

    @Transactional
    @Secured({"ROLE_STAFF", "ROLE_ADMIN"})
    public void updateSchedule(Long id, ScheduleUpdateDto dto) {
        Schedule existing = findById(id);

        Group group = null;
        if (dto.groupId() != null) {
            group = groupService.getReferenceById(dto.groupId());
        }
        Course course = courseService.getReferenceById(dto.courseId());
        Teacher teacher = teacherService.getReferenceById(dto.teacherId());
        Room room = roomService.getReferenceById(dto.roomId());
        LessonSlot lessonSlot = lessonSlotService.getReferenceById(dto.lessonSlotId());
        LocalDate localDate = dto.lessonDate();

        existing.setLessonDate(localDate);
        existing.setDayOfWeek(localDate.getDayOfWeek());
        existing.setLessonSlot(lessonSlot);
        existing.setCourse(course);
        existing.setGroup(group);
        existing.setRoom(room);
        existing.setTeacher(teacher);

        auditLogService.logSuccess("Schedule", id.toString(),"update");
    }

    @Transactional
    @Secured({"ROLE_STAFF", "ROLE_ADMIN"})
    public void deleteSchedule(Long id) {
        scheduleRepository.deleteById(id);
        auditLogService.logSuccess("Schedule",id.toString(), "delete");

    }

    private Schedule prepareSchedule(ScheduleFormDto dto){

        Group group = null;
        if (dto.groupId() != null) {
            group = groupService.getReferenceById(dto.groupId());
        }
        Course course = courseService.getReferenceById(dto.courseId());
        Teacher teacher = teacherService.getReferenceById(dto.teacherId());
        Room room = roomService.getReferenceById(dto.roomId());
        LessonSlot lessonSlot =  lessonSlotService.getReferenceById(dto.lessonSlotId());

        return scheduleMapper.toEntity(dto, lessonSlot, course, group, teacher, room);

    }

    private Specification<Schedule> buildFromFilterForTeacher(ScheduleFilterForTeacher filter){
        return Specification
                .where(ScheduleSpecifications.hasGroupIds(filter.groupIds()))
                .and(ScheduleSpecifications.hasCourseIds(filter.courseIds()))
                .and(ScheduleSpecifications.hasRoomIds(filter.roomIds()))
                .and(ScheduleSpecifications.lessonDateBetween(filter.from(), filter.to()));
    }

    private Specification<Schedule> buildFromFilterForStudent(ScheduleFilterForStudent filter){
        return Specification
                .where()
    }

}
