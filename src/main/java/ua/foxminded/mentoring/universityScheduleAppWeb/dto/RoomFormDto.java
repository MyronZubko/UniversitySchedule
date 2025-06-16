package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record RoomFormDto(
        Long roomNumber,
        String roomName,
        String roomDescription
) {
}
