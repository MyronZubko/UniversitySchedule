package ua.foxminded.mentoring.universityScheduleAppWeb.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Schedule;

import java.time.LocalDate;
import java.util.List;


public interface ScheduleRepository extends JpaRepository<Schedule, Long>, JpaSpecificationExecutor<Schedule> {

    List<Schedule> findByGroupId(Long groupId);

    List<Schedule> findByLessonDateBetween(LocalDate start, LocalDate end);
    List<Schedule> findByRoomIdAndLessonDate(Long roomId, LocalDate date);
    boolean existsByRoomIdAndLessonDate(Long roomId, LocalDate date);

    boolean existsByLessonDateAndLessonSlotIdAndTeacherId(LocalDate date, Long slotId, Long teacherId);
    boolean existsByLessonDateAndLessonSlotIdAndRoomId(LocalDate date, Long slotId, Long roomId);

    boolean existsByLessonDateAndLessonSlotIdAndGroupId(LocalDate date, Long slotId, Long groupId);
    boolean existsByLessonDateAndLessonSlotIdAndGroupIdAndCourseId(LocalDate date, Long slotId,
                                                                   Long groupId, Long courseId);

}
