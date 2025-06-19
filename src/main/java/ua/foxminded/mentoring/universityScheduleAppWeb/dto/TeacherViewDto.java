package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record TeacherViewDto(
        Long id,
        String firstName,
        String lastName,
        String departmentName
) {}
