package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record TeacherDto(
        Long id,
        String firstName,
        String lastName,
        String departmentName
) {}
