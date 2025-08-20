package ua.foxminded.mentoring.universityScheduleAppWeb.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.LessonSlot;

public interface LessonSlotRepository extends JpaRepository<LessonSlot, Long> {
}
