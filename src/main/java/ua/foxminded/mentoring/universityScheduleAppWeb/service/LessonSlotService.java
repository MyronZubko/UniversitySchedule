package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.LessonSlot;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;
import ua.foxminded.mentoring.universityScheduleAppWeb.exception.LessonSlotNotFoundException;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.LessonSlotRepository;

@Service
@Transactional(readOnly = true)
public class LessonSlotService {
    private final LessonSlotRepository lessonSlotRepository;

    public LessonSlotService(LessonSlotRepository lessonSlotRepository) {
        this.lessonSlotRepository = lessonSlotRepository;
    }

    public LessonSlot findById(Long id){
        return lessonSlotRepository.findById(id)
                .orElseThrow(()-> new LessonSlotNotFoundException("Lesson slot with ID " + id + " not found."));
    }
    public LessonSlot getReferenceById(Long id) {
        return lessonSlotRepository.getReferenceById(id);
    }
}
