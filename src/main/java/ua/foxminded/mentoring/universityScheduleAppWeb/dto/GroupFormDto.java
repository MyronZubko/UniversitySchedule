package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

public record GroupFormDto(
        String groupName,
        Long departmentId,
        Long academicAdvisorId

) {
}
