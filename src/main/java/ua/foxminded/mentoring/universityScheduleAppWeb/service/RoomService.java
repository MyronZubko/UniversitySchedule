package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.annotation.Auditable;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;
import ua.foxminded.mentoring.universityScheduleAppWeb.exception.RoomNotFoundException;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.RoomMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.RoomRepository;


@Service
@Transactional(readOnly = true)
public class RoomService {
    private final RoomRepository roomRepository;
    private final AuditLogService auditLogService;
    private final RoomMapper roomMapper;


    public RoomService(RoomRepository roomRepository,
                       AuditLogService auditLogService,
                       RoomMapper roomMapper) {
        this.roomRepository = roomRepository;
        this.auditLogService = auditLogService;
        this.roomMapper = roomMapper;
    }

    public Room findById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RoomNotFoundException("Room with ID " + id + " not found"));
    }

    public Room getReferenceById(Long roomId) {
        return roomRepository.getReferenceById(roomId);
    }

    public Page<Room> findAllRooms(Pageable pageable) {
        return roomRepository.findAll(pageable);
    }

    public Page<RoomViewDto> findAllRoomDtos(Pageable pageable) {
        return roomMapper.toDtoPage(findAllRooms(pageable));
    }


    @Transactional
    @Secured("ROLE_ADMIN")
    public void createRoom(RoomFormDto dto) {
        Room room = roomMapper.toEntity(dto);
        Room savedRoom = roomRepository.save(room);
        auditLogService.logSuccess("Room", savedRoom.getId().toString(), "create");
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void updateRoom(Long id, Room room) {
        Room existingRoom = findById(id);

        existingRoom.setRoomNumber(room.getRoomNumber());
        existingRoom.setRoomName(room.getRoomName());
        existingRoom.setRoomDescription(room.getRoomDescription());

        auditLogService.logSuccess("Room", id.toString(), "update");
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteRoom(Long id) {
        roomRepository.deleteById(id);
        auditLogService.logSuccess("Room", id.toString(), "delete");
    }

}
