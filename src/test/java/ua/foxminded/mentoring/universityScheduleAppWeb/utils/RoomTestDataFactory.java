package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import com.github.javafaker.Faker;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;

public class RoomTestDataFactory {

    public static final Faker faker = new Faker();
    public static Room createDefaultRoom() {
        return Room.builder()
                .roomName("Computer Science Room")
                .roomNumber(1234L)
                .roomDescription("Computer Science description")
                .build();
    }

    public static RoomFormDto createRandomRomeFormDto(){
        return RoomFormDto.builder()
                .roomNumber(faker.number().numberBetween(2L, 45L))
                .roomDescription(faker.lorem().sentence(10))
                .roomName(faker.educator().course() + " Room")
                .build();
    }

    public static RoomViewDto createRandomRoomViewDto(){
        return RoomViewDto.builder()
                .roomNumber(faker.number().numberBetween(2L, 45L))
                .roomDescription(faker.lorem().sentence(10))
                .roomName(faker.educator().course() + " Room")
                .build();
    }



}
