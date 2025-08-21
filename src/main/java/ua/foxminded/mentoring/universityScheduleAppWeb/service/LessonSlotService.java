package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    public LessonSlotService(LessonSlotRepository lessonSlotRepository,
                             LessonSlotMapper lessonSlotMapper) {
        this.lessonSlotRepository = lessonSlotRepository;
        this.lessonSlotMapper = lessonSlotMapper;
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
}
