package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record StudentCreationDto(
        String firstName,
        String lastName,
        Long groupId,
        String userName,
        String password
) {

}
