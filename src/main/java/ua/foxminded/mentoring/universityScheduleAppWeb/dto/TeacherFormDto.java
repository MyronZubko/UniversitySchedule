package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record TeacherFormDto(
        String firstName,
        String lastName,
        Long departmentId,
        String userName,
        String password
) {
}
