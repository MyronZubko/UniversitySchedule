package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;

public class RoomTestDataFactory {
    public static Room createDefaultRoom() {
        return Room.builder()
                .roomName("Computer Science Room")
                .roomNumber(1234L)
                .roomDescription("Computer Science description")
                .build();
    }

}
