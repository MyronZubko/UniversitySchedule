package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record GroupViewDto(
        Long id,
        String groupName,
        Long teacherId,
        Long departmentId
) {}
