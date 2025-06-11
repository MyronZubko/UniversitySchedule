package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record RoomDto(
        Long id,
        Long roomNumber,
        String roomName,
        String roomDescription
) {}
