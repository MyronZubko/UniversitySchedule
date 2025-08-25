package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.exception.ScheduleNotFoundException;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.ScheduleMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.ScheduleRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.ScheduleTestDataFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleServiceTest {

    @Mock
    private ScheduleRepository scheduleRepository;
    @Mock
    private CourseService courseService;
    @Mock
    private GroupService groupService;
    @Mock
    private TeacherService teacherService;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private ScheduleMapper scheduleMapper;
    @Mock
    private RoomService roomService;
    @Mock
    private LessonSlotService lessonSlotService;
    @Mock
    private StudentService studentService;

    @InjectMocks
    private ScheduleService scheduleService;

    private Schedule schedule;
    private ScheduleFormDto formDto;
    private ScheduleUpdateDto updateDto;

    @BeforeEach
    void setUp() {
        schedule = ScheduleTestDataFactory.createFullSchedule();
        formDto = ScheduleTestDataFactory.createRandomScheduleFormDto();
        updateDto = ScheduleTestDataFactory.createRandomScheduleUpdateDto();
    }

    @Test
    void findById_ShouldReturnSchedule() {
        Long id = 1L;
        when(scheduleRepository.findById(id)).thenReturn(Optional.of(schedule));
        Schedule result = scheduleService.findById(id);
        assertNotNull(result);
        assertEquals(schedule, result);
    }

    @Test
    void findById_ShouldThrowIfNotFound() {
        Long id = 2L;
        when(scheduleRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ScheduleNotFoundException.class, () -> scheduleService.findById(id));
    }

    @Test
    void createSchedule_ShouldSaveAndLog() {
        Long id = 23L;
        when(scheduleMapper.toEntity(any(), any(), any(), any(), any(), any())).thenReturn(schedule);
        when(scheduleRepository.save(schedule)).thenAnswer(invocation -> {
                schedule.setId(id);
                return schedule;
        });
        scheduleService.createSchedule(formDto);
        verify(scheduleRepository).save(schedule);
        verify(auditLogService).logSuccess(eq("Schedule"), anyString(), eq("create"));
    }

    @Test
    void updateSchedule_ShouldUpdateFieldsAndLog() {
        Long id = 3L;
        when(scheduleRepository.findById(id)).thenReturn(Optional.of(schedule));
        when(courseService.getReferenceById(any())).thenReturn(new Course());
        when(groupService.getReferenceById(any())).thenReturn(new Group());
        when(roomService.getReferenceById(any())).thenReturn(new Room());
        when(teacherService.getReferenceById(any())).thenReturn(new Teacher());
        when(lessonSlotService.getReferenceById(any())).thenReturn(new LessonSlot());

        scheduleService.updateSchedule(id, updateDto);

        verify(auditLogService).logSuccess("Schedule", id.toString(), "update");
    }

    @Test
    void deleteSchedule_ShouldCallRepositoryAndLog() {
        Long id = 4L;
        scheduleService.deleteSchedule(id);
        verify(scheduleRepository).deleteById(id);
        verify(auditLogService).logSuccess("Schedule", id.toString(), "delete");
    }

    @Test
    void findByGroupId_ShouldReturnSchedules() {
        Long groupId = 5L;
        when(scheduleRepository.findByGroupId(groupId)).thenReturn(List.of(schedule));
        List<Schedule> result = scheduleService.findByGroupId(groupId);
        assertEquals(1, result.size());
    }

    @Test
    void findByDateBetween_ShouldReturnSchedules() {
        LocalDate from = LocalDate.now();
        LocalDate to = from.plusDays(5);
        when(scheduleRepository.findByLessonDateBetween(from, to)).thenReturn(List.of(schedule));
        List<Schedule> result = scheduleService.findByDateBetween(from, to);
        assertEquals(1, result.size());
    }

    @Test
    void existsByRoomIdAndDate_ShouldReturnTrue() {
        when(scheduleRepository.existsByRoomIdAndLessonDate(any(), any())).thenReturn(true);
        assertTrue(scheduleService.existsByRoomIdAndDate(1L, LocalDate.now()));
    }


}
