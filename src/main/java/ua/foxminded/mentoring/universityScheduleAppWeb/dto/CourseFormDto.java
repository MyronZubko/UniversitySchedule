package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import java.util.List;

public record CourseFormDto(
        String courseName,
        String courseDescription,
        Long departmentId

) {
}
