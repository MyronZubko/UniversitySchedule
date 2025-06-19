package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RoomMapper {

    RoomViewDto toDto(Room room);

    List<RoomViewDto> toDtoList(List<Room> rooms);

    default Page<RoomViewDto> toDtoPage(Page<Room> page) {
        return page.map(this::toDto);
    }


    Room toEntity(RoomFormDto dto);
}
