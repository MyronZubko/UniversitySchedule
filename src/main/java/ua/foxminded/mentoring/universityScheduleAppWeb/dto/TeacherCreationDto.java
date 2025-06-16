package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record TeacherCreationDto(
        String firstName,
        String lastName,
        Long departmentId,
        String userName,
        String password
) {
}
