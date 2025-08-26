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
                .withRoomNumber(faker.number().numberBetween(2L, 45L))
                .withRoomDescription(faker.lorem().sentence(10))
                .withRoomName(faker.educator().course() + " Room")
                .build();
    }

    public static RoomViewDto createRandomRoomViewDto(){
        return RoomViewDto.builder()
                .withRoomNumber(faker.number().numberBetween(2L, 45L))
                .withRoomDescription(faker.lorem().sentence(10))
                .withRoomName(faker.educator().course() + " Room")
                .build();
    }



}
