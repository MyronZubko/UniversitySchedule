package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleFormDto(
        Long id,
        LocalDate lessonDate,
        LocalTime startTime,
        LocalTime endTime,
        Long courseId,
        Long groupId,
        Long teacherId,
        Long roomId
) {
}
