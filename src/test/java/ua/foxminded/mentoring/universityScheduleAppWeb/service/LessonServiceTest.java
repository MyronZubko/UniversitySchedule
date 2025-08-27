package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.LessonSlotFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.LessonSlotViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.LessonSlot;
import ua.foxminded.mentoring.universityScheduleAppWeb.exception.LessonSlotNotFoundException;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.LessonSlotMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.LessonSlotRepository;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LessonSlotServiceTest {

    @Mock
    private LessonSlotRepository lessonSlotRepository;

    @Mock
    private LessonSlotMapper lessonSlotMapper;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private LessonSlotService service;

    private LessonSlot slot1;
    private LessonSlot slot2;

    @BeforeEach
    void setUp() {
        slot1 = LessonSlot.builder()
                .id(1L)
                .slotNumber(1L)
                .startTime(LocalTime.of(8, 30))
                .endTime(LocalTime.of(10, 0))
                .build();

        slot2 = LessonSlot.builder()
                .id(2L)
                .slotNumber(2L)
                .startTime(LocalTime.of(10, 10))
                .endTime(LocalTime.of(11, 40))
                .build();
    }

    @Test
    void findById_whenFound_returnsEntity() {
        when(lessonSlotRepository.findById(1L)).thenReturn(Optional.of(slot1));

        LessonSlot result = service.findById(1L);

        assertThat(result).isEqualTo(slot1);
        verify(lessonSlotRepository).findById(1L);
        verifyNoMoreInteractions(lessonSlotRepository, lessonSlotMapper, auditLogService);
    }

    @Test
    void findById_whenNotFound_throwsException() {
        when(lessonSlotRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(LessonSlotNotFoundException.class)
                .hasMessageContaining("99");

        verify(lessonSlotRepository).findById(99L);
        verifyNoMoreInteractions(lessonSlotRepository, lessonSlotMapper, auditLogService);
    }

    @Test
    void getReferenceById_delegatesToRepository() {
        when(lessonSlotRepository.getReferenceById(2L)).thenReturn(slot2);

        LessonSlot ref = service.getReferenceById(2L);

        assertThat(ref).isEqualTo(slot2);
        verify(lessonSlotRepository).getReferenceById(2L);
        verifyNoMoreInteractions(lessonSlotRepository, lessonSlotMapper, auditLogService);
    }

    @Test
    void findAllLessonSlot_returnsPageFromRepository() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("slotNumber"));
        Page<LessonSlot> page = new PageImpl<>(List.of(slot1, slot2), pageable, 2);

        when(lessonSlotRepository.findAll(pageable)).thenReturn(page);

        Page<LessonSlot> result = service.findAllLessonSlot(pageable);

        assertThat(result.getContent()).containsExactly(slot1, slot2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        verify(lessonSlotRepository).findAll(pageable);
        verifyNoMoreInteractions(lessonSlotRepository, lessonSlotMapper, auditLogService);
    }

    @Test
    void findAllLessonSlotDtos_mapsEntitiesToViewDtos() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<LessonSlot> entityPage = new PageImpl<>(List.of(slot1, slot2), pageable, 2);

        LessonSlotViewDto dto1 = new LessonSlotViewDto(
                1L,
                1L,
                LocalTime.of(8,30),
                LocalTime.of(10,0));
        LessonSlotViewDto dto2 = new LessonSlotViewDto(
                2L,
                2L,
                LocalTime.of(10,10),
                LocalTime.of(11,40));
        Page<LessonSlotViewDto> dtoPage = new PageImpl<>(List.of(dto1, dto2), pageable, 2);

        when(lessonSlotRepository.findAll(pageable)).thenReturn(entityPage);
        when(lessonSlotMapper.toViewDtoPage(entityPage)).thenReturn(dtoPage);

        Page<LessonSlotViewDto> result = service.findAllLessonSlotDtos(pageable);

        assertThat(result.getContent()).containsExactly(dto1, dto2);
        verify(lessonSlotRepository).findAll(pageable);
        verify(lessonSlotMapper).toViewDtoPage(entityPage);
        verifyNoMoreInteractions(lessonSlotRepository, lessonSlotMapper, auditLogService);
    }

    @Test
    void createLessonSlot_mapsSavesAndLogs() {
        LessonSlotFormDto formDto = new LessonSlotFormDto(1L,
                LocalTime.of(8, 30), LocalTime.of(10, 0));
        LessonSlot toSave = LessonSlot.builder()
                .slotNumber(1L).startTime(LocalTime.of(8,30))
                .endTime(LocalTime.of(10,0)).build();
        LessonSlot saved = LessonSlot.builder()
                .id(10L)
                .slotNumber(1L)
                .startTime(LocalTime.of(8,30))
                .endTime(LocalTime.of(10,0)).build();

        when(lessonSlotMapper.toEntity(formDto)).thenReturn(toSave);
        when(lessonSlotRepository.save(toSave)).thenReturn(saved);

        service.createLessonSlot(formDto);

        verify(lessonSlotMapper).toEntity(formDto);
        verify(lessonSlotRepository).save(toSave);
        verify(auditLogService).logSuccess("Lesson Slot", "10", "create");
        verifyNoMoreInteractions(lessonSlotRepository, lessonSlotMapper, auditLogService);
    }

    @Test
    void deleteLessonSlot_whenFound_deletesAndLogs() {
        when(lessonSlotRepository.findById(1L)).thenReturn(Optional.of(slot1));

        service.deleteLessonSlot(1L);

        verify(lessonSlotRepository).findById(1L);
        verify(lessonSlotRepository).delete(slot1);
        verify(auditLogService).logSuccess("Lesson Slot", "1", "delete");
        verifyNoMoreInteractions(lessonSlotRepository, lessonSlotMapper, auditLogService);
    }

    @Test
    void deleteLessonSlot_whenNotFound_throwsAndDoesNotDelete() {
        when(lessonSlotRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteLessonSlot(999L))
                .isInstanceOf(LessonSlotNotFoundException.class);

        verify(lessonSlotRepository).findById(999L);
        verify(lessonSlotRepository, never()).delete(any());
        verifyNoInteractions(auditLogService);
        verifyNoMoreInteractions(lessonSlotRepository, lessonSlotMapper);
    }
}
