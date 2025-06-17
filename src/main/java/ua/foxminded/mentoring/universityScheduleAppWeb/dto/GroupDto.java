package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record GroupDto (
        Long id,
        String groupName,
        Long teacherId,
        Long departmentId
) {}
