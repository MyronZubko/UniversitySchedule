package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.ScheduleMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.ScheduleRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.ScheduleTestDataFactory;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleServiceTest {

    @Mock
    private ScheduleRepository scheduleRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private GroupService groupService;

    @Mock
    private CourseService courseService;

    @Mock
    private TeacherService teacherService;

    @Mock
    private RoomService roomService;
    @Mock
    private ScheduleMapper scheduleMapper;

    @InjectMocks
    private ScheduleService scheduleService;
    private Schedule defaultSchedule;

    @BeforeEach
    void setUp() {
        defaultSchedule = ScheduleTestDataFactory.createFullSchedule();
    }

    @Test
    void findById_ShouldReturnSchedule() {
        Long id = 333L;
        Schedule existing = defaultSchedule;
        existing.setId(id);

        when(scheduleRepository.findById(id)).thenReturn(Optional.of(existing));
        Schedule result = scheduleService.findById(id);
        assertNotNull(result);
        assertEquals(333L, result.getId());
        assertEquals(existing, result);
        verify(scheduleRepository).findById(id);
        verifyNoMoreInteractions(scheduleRepository);
    }

    @Test
    void findById_WhenNotFound_ShouldThrowException() {
        Long id = 9999L;
        when(scheduleRepository.findById(9999L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> scheduleService.findById(id)
        );
        assertTrue(ex.getMessage().contains("Entity with ID " + id + " not found."));
        verify(scheduleRepository).findById(id);
        verifyNoMoreInteractions(scheduleRepository);
    }

    @Test
    void createSchedule_ShouldCallSave() {
        when(scheduleRepository.save(any(Schedule.class))).thenReturn(defaultSchedule);
        scheduleService.createSchedule(defaultSchedule);
        verify(scheduleRepository).save(any(Schedule.class));
        verifyNoMoreInteractions(scheduleRepository);
    }

    @Test
    void createSchedule_WhenRepositoryThrowsDataException_ShouldPropagateException() {
        when(scheduleRepository.save(any(Schedule.class)))
                .thenThrow(new DataIntegrityViolationException("Constraint violation"));
        DataIntegrityViolationException ex = assertThrows(
                DataIntegrityViolationException.class,
                () -> scheduleService.createSchedule(defaultSchedule)
        );
        assertTrue(ex.getMessage().contains("Constraint violation"));
        verify(scheduleRepository).save(any(Schedule.class));
        verifyNoMoreInteractions(scheduleRepository);
    }

    @Test
    void deleteScheduleById_shouldCallDelete() {
        Long id = 6L;
        scheduleService.deleteSchedule(id);
        verify(scheduleRepository).deleteById(id);
        verifyNoMoreInteractions(scheduleRepository);
    }

    @Test
    void deleteScheduleById_WhenNotFoundSchedule_ShouldThrowsException() {
        Long id = 7L;
        doThrow(new EmptyResultDataAccessException(1)).when(scheduleRepository).deleteById(id);
        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> scheduleService.deleteSchedule(id)
        );
        assertTrue(ex.getMessage().contains("Schedule with ID " + id + " not found"));
        verify(scheduleRepository).deleteById(id);
        verifyNoMoreInteractions(scheduleRepository);
    }

    @Test
    void updateSchedule_WhenFound_ShouldReturnUpdatedSchedule() {
        Long id = 42L;
        Schedule existing = defaultSchedule;
        existing.setId(id);

        Schedule updated = Schedule.builder()
                .lessonDate(LocalDate.of(2026, 1, 1))
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 30))
                .course(Course.builder().courseName("New Course").build())
                .group(Group.builder().groupName("New Group").build())
                .room(Room.builder().roomName("New Room").build())
                .teacher(Teacher.builder().userName("new_teacher").build())
                .build();

        when(scheduleRepository.findById(id)).thenReturn(Optional.of(existing));

        Schedule result = scheduleService.updateSchedule(id, updated);

        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals(LocalDate.of(2026, 1, 1), result.getLessonDate());
        assertEquals(LocalTime.of(9, 0), result.getStartTime());
        assertEquals(LocalTime.of(10, 30), result.getEndTime());
        assertEquals("New Course", result.getCourse().getCourseName());
        assertEquals("New Group", result.getGroup().getGroupName());
        assertEquals("New Room", result.getRoom().getRoomName());
        assertEquals("new_teacher", result.getTeacher().getUserName());

        verify(scheduleRepository).findById(id);
        verifyNoMoreInteractions(scheduleRepository);
    }

    @Test
    void updateSchedule_WhenNotFound_ShouldThrowEntityNotFoundException() {
        Long id = 99L;
        when(scheduleRepository.findById(id)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> scheduleService.updateSchedule(id, defaultSchedule)
        );
        assertTrue(ex.getMessage().contains("Schedule with ID " + id + " not found"));

        verify(scheduleRepository).findById(id);
        verifyNoMoreInteractions(scheduleRepository);
    }

    @Test
    void registerSchedule_shouldReturnMappedSchedule() {
        // given
        Long groupId = 1L;
        Long courseId = 2L;
        Long teacherId = 3L;
        Long roomId = 4L;

        ScheduleFormDto dto = new ScheduleFormDto(
                LocalDate.of(2025, 6, 25),
                LocalTime.of(10, 0),
                LocalTime.of(11, 30),
                courseId,
                groupId,
                teacherId,
                roomId
        );

        Group group = new Group();
        Course course = new Course();
        Teacher teacher = new Teacher();
        Room room = new Room();
        Schedule expectedSchedule = new Schedule();

        when(groupService.getReferenceById(groupId)).thenReturn(group);
        when(courseService.getReferenceById(courseId)).thenReturn(course);
        when(teacherService.getReferenceById(teacherId)).thenReturn(teacher);
        when(roomService.getReferenceById(roomId)).thenReturn(room);
        when(scheduleMapper.toEntity(dto, course, group, teacher, room)).thenReturn(expectedSchedule);

        Schedule actualSchedule = scheduleService.registerSchedule(dto);

        assertEquals(expectedSchedule, actualSchedule);
        verify(groupService).getReferenceById(groupId);
        verify(courseService).getReferenceById(courseId);
        verify(teacherService).getReferenceById(teacherId);
        verify(roomService).getReferenceById(roomId);
        verify(scheduleMapper).toEntity(dto, course, group, teacher, room);
    }
}
