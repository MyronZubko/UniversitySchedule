package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.LessonSlotFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.LessonSlotViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.LessonSlot;
import ua.foxminded.mentoring.universityScheduleAppWeb.exception.LessonSlotNotFoundException;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.LessonSlotMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.LessonSlotRepository;

@Service
@Transactional(readOnly = true)
public class LessonSlotService {
    private final LessonSlotRepository lessonSlotRepository;
    private final LessonSlotMapper lessonSlotMapper;

    private final AuditLogService auditLogService;

    public LessonSlotService(LessonSlotRepository lessonSlotRepository,
                             LessonSlotMapper lessonSlotMapper,
                             AuditLogService auditLogService) {
        this.lessonSlotRepository = lessonSlotRepository;
        this.lessonSlotMapper = lessonSlotMapper;
        this.auditLogService = auditLogService;
    }

    public LessonSlot findById(Long id){
        return lessonSlotRepository.findById(id)
                .orElseThrow(()-> new LessonSlotNotFoundException("Lesson slot with ID " + id + " not found."));
    }
    public LessonSlot getReferenceById(Long id) {
        return lessonSlotRepository.getReferenceById(id);
    }

    public Page<LessonSlot> findAllLessonSlot(Pageable pageable){
        return lessonSlotRepository.findAll(pageable);
    }

    public Page<LessonSlotViewDto> findAllLessonSlotDtos(Pageable pageable){
        return lessonSlotMapper.toViewDtoPage(findAllLessonSlot(pageable));
    }
    @Transactional
    @Secured("ROLE_ADMIN")
    public void createLessonSlot(LessonSlotFormDto dto){
        LessonSlot slot = lessonSlotMapper.toEntity(dto);
        LessonSlot savedSlot = lessonSlotRepository.save(slot);
        auditLogService.logSuccess("Lesson Slot", savedSlot.getId().toString(), "create");
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteLessonSlot(Long id){
        LessonSlot lessonSlot = findById(id);
        lessonSlotRepository.delete(lessonSlot);
        auditLogService.logSuccess("Lesson Slot", id.toString(), "delete");
    }


}
