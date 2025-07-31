package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.RoomMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.RoomRepository;

import static org.springframework.util.StringUtils.capitalize;

@Service
@Transactional(readOnly = true)
public class RoomService {
    private final RoomRepository roomRepository;
    private final AuditLogService auditLogService;
    private final RoomMapper roomMapper;

    private final Logger logger = LoggerFactory.getLogger(RoomService.class);

    public RoomService(RoomRepository roomRepository,
                       AuditLogService auditLogService,
                       RoomMapper roomMapper) {
        this.roomRepository = roomRepository;
        this.auditLogService = auditLogService;
        this.roomMapper = roomMapper;
    }

    public Room findById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Room with ID " + id + " not found"));
    }
    public Room getReferenceById(Long roomId) {
        return roomRepository.getReferenceById(roomId);
    }

    public Page<Room> findAllRooms(Pageable pageable) {
        return roomRepository.findAll(pageable);
    }

    public Page<RoomViewDto> findAllRoomDtos(Pageable pageable){
        return roomMapper.toDtoPage(findAllRooms(pageable));
    }


    @Transactional
    @Secured("ROLE_ADMIN")
    public void createRoom(RoomFormDto dto) {
        Room room = roomMapper.toEntity(dto);
        try {
            Room savedRoom = roomRepository.save(room);
            logSuccess(savedRoom.getId(), "create");

        } catch (DataIntegrityViolationException ex) {
            logFailure(room.getRoomName(), "create", ex);
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void updateRoom(Long id, Room room) {
        Room existingRoom = findById(id);

        existingRoom.setRoomNumber(room.getRoomNumber());
        existingRoom.setRoomName(room.getRoomName());
        existingRoom.setRoomDescription(room.getRoomDescription());

        try {
            roomRepository.save(existingRoom);
            logSuccess(id, "update");
        } catch (DataIntegrityViolationException ex){
            logFailure(id.toString(), "update", ex);
        }

    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteRoom(Long id) {
        try {
            roomRepository.deleteById(id);
            logSuccess(id, "delete");
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("Room with ID " + id + " not found");
        } catch (DataIntegrityViolationException ex) {
            logFailure(id.toString(), "delete", ex);
            throw ex;
        }
    }

    private void logSuccess(Long id, String action) {
        logger.info("Room with ID {} successfully {}.", id, action);
        auditLogService.log(
                capitalize(action) + " Room",
                "Room ID " + id,
                "Successfully " + getPastTense(action));
    }

    private void logFailure(String identifier, String action, Exception ex) {
        logger.error("Failed to {} room with ID {}: {} ", action, identifier, ex.getMessage());
        auditLogService.log(
                capitalize(action) + " Room",
                "Room ID " + identifier,
                "Failure " + getPastTense(action));

    }

    private String getPastTense(String action) {
        return switch (action.toLowerCase()) {
            case "delete" -> "deleted";
            case "update" -> "updated";
            case "create" -> "created";
            default -> action + "ed";
        };
    }

}
