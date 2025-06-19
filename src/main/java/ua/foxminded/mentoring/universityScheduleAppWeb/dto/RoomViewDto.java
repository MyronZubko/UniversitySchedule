package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record RoomViewDto(
        Long id,
        Long roomNumber,
        String roomName,
        String roomDescription
) {}
