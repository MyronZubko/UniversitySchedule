package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.RoomTestDataFactory;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class RoomMapperTest {

    private static RoomMapper mapper;

    @BeforeAll
    static void setup() {
        mapper = Mappers.getMapper(RoomMapper.class);
    }

    @Test
    void toDto_WithValidRoom_ShouldMapFieldsCorrectly() {
        Room room = RoomTestDataFactory.createDefaultRoom();
        room.setId(10L);
        RoomViewDto dto = mapper.toDto(room);
        assertThat(dto.id()).isEqualTo(10L);
        assertThat(dto.roomName()).isEqualTo("Computer Science Room");
        assertThat(dto.roomNumber()).isEqualTo(1234L);
        assertThat(dto.roomDescription()).isEqualTo("Computer Science description");
    }

    @Test
    void toDtoList_WithMultipleRooms_ShouldReturnListOfDtos() {
        Room r1 = RoomTestDataFactory.createDefaultRoom();
        r1.setId(1L);
        Room r2 = RoomTestDataFactory.createDefaultRoom();
        r2.setId(2L);
        List<Room> rooms = Arrays.asList(r1, r2);
        List<RoomViewDto> dtos = mapper.toDtoList(rooms);
        assertThat(dtos).hasSize(2);
        assertThat(dtos).extracting(RoomViewDto::id).containsExactly(1L, 2L);
        assertThat(dtos).extracting(RoomViewDto::roomName).allMatch(name -> name.equals("Computer Science Room"));
    }

    @Test
    void toDtoList_WithEmptyList_ShouldReturnEmptyList() {
        List<RoomViewDto> dtos = mapper.toDtoList(Collections.emptyList());
        assertThat(dtos).isEmpty();
    }

    @Test
    void toDtoPage_WithPageOfRooms_ShouldReturnPageOfDtos() {
        Room room = RoomTestDataFactory.createDefaultRoom();
        room.setId(5L);
        Page<Room> page = new PageImpl<>(Collections.singletonList(room));
        Page<RoomViewDto> dtoPage = mapper.toDtoPage(page);
        assertThat(dtoPage).isNotNull();
        assertThat(dtoPage.getContent()).hasSize(1);
        RoomViewDto dto = dtoPage.getContent().get(0);
        assertThat(dto.id()).isEqualTo(5L);
        assertThat(dto.roomName()).isEqualTo("Computer Science Room");
    }
}
