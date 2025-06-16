package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RoomMapper {

    RoomDto toDto(Room room);

    List<RoomDto> toDtoList(List<Room> rooms);

    default Page<RoomDto> toDtoPage(Page<Room> page) {
        return page.map(this::toDto);
    }

    @Mapping(source = "room", target = "room")
    Room toEntity(RoomFormDto dto);
}
