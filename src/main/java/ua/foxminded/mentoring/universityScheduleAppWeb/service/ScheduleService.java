package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;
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

    private final Logger logger = LoggerFactory.getLogger(ScheduleService.class);

    public ScheduleService(ScheduleRepository scheduleRepository, CourseService courseService,
                           GroupService groupService, TeacherService teacherService, AuditLogService auditLogService,
                           ScheduleMapper scheduleMapper, RoomService roomService) {
        this.scheduleRepository = scheduleRepository;
        this.courseService = courseService;
        this.groupService = groupService;
        this.teacherService = teacherService;
        this.auditLogService = auditLogService;
        this.scheduleMapper = scheduleMapper;
        this.roomService = roomService;
    }

    public Schedule findById(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Entity with ID " + id + " not found."));
    }

    public List<Schedule> findByTeacherId(Long teacherId) {
        return scheduleRepository.findByTeacherId(teacherId);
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

    public boolean existsByByRoomIdAndDate(Long roomId, LocalDate date) {
        return scheduleRepository.existsByRoomIdAndLessonDate(roomId, date);
    }

    public boolean existsById(Long id) {
        return scheduleRepository.existsById(id);
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public Schedule createSchedule(Schedule schedule) {

        try {
            Schedule savedSchedule = scheduleRepository.save(schedule);
            logger.info("Schedule with name '{}' successfully created", savedSchedule.getCourse().getCourseName());
            auditLogService.log("Create schedule", "Schedule: " + savedSchedule.getId(),
                    "Successfully create" );
            return savedSchedule;
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to create schedule '{}': {}", schedule.getCourse().getCourseName(), ex.getMessage());
            throw ex;
        }

    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public Schedule updateSchedule(Long id, Schedule updatedSchedule) {
        Schedule existing = scheduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Schedule with ID " + id + " not found"));
        existing.setLessonDate(updatedSchedule.getLessonDate());
        existing.setStartTime(updatedSchedule.getStartTime());
        existing.setEndTime(updatedSchedule.getEndTime());
        existing.setCourse(updatedSchedule.getCourse());
        existing.setGroup(updatedSchedule.getGroup());
        existing.setRoom(updatedSchedule.getRoom());
        existing.setTeacher(updatedSchedule.getTeacher());

        return existing;

    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteSchedule(Long id) {

        try {
            scheduleRepository.deleteById(id);
            logger.info("Schedule with ID {} successfully deleted", id);
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("Schedule with ID " + id + " not found");
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to delete schedule '{}': {}", id, ex.getMessage());
            throw ex;
        }
    }

    public ScheduleFormDto convertAndSaveSchedule(ScheduleFormDto dto){
        Group group = groupService.getReferenceById(dto.groupId());
        Course course = courseService.getReferenceById(dto.courseId());
        Teacher teacher = teacherService.getReferenceById(dto.teacherId());
        Room room = roomService.getReferenceById(dto.roomId());

        Schedule schedule =  scheduleMapper.toEntity(dto, course, group, teacher, room);

        Schedule savedSchedule = createSchedule(schedule);
        return  scheduleMapper.toDto(savedSchedule);
    }

}
