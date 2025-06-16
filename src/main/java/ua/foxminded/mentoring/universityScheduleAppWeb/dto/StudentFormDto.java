package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record StudentFormDto(
        String firstName,
        String lastName,
        Long groupId,
        String userName,
        String password
) {

}
