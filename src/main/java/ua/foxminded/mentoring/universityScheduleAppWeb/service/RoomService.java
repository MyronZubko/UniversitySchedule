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
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.RoomMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.RoomRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RoomService {
    private final RoomRepository roomRepository;

    private final RoomMapper roomMapper;
    private final AuditLogService auditLogService;

    private final Logger logger = LoggerFactory.getLogger(RoomService.class);

    public RoomService(RoomRepository roomRepository, RoomMapper roomMapper,
                       AuditLogService auditLogService) {
        this.roomRepository = roomRepository;
        this.roomMapper = roomMapper;
        this.auditLogService = auditLogService;
    }

    public Room findById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Room with ID " + id + " not found"));
    }
    public Room getReferenceById(Long roomId) {
        if (!roomRepository.existsById(roomId)) {
            throw new EntityNotFoundException("Room with ID " + roomId + " not found");
        }
        return roomRepository.getReferenceById(roomId);
    }

    public Page<Room> findAllRooms(Pageable pageable) {
        return roomRepository.findAll(pageable);
    }
    public List<Room> findAllRoomsAsList(){
        return roomRepository.findAll();
    }


    @Transactional
    @Secured("ROLE_ADMIN")
    public Room createRoom(Room room) {

        try {
            Room savedRoom = roomRepository.save(room);
            logger.info("Room with name [{}] successfully created", savedRoom.getRoomName());
            auditLogService.log("CREATE", "Room");
            return savedRoom;
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to create room with Name {}: {} ", room.getRoomName(), ex.getMessage());
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public Room updateRoom(Long id, Room room) {
        Room existingRoom = roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Room with ID " + id + "not found"));

        existingRoom.setRoomNumber(room.getRoomNumber());
        existingRoom.setRoomName(room.getRoomName());
        existingRoom.setRoomDescription(room.getRoomDescription());
        return existingRoom;

    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteRoom(Long id) {
        try {
            roomRepository.deleteById(id);
            logger.info("Room with ID {} successfully deleted", id);
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("Room with ID " + id + " not found");
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to delete room with ID {}: {} ", id, ex.getMessage());
            throw ex;
        }
    }

    public Room registerRoom(RoomFormDto dto){
        return roomMapper.toEntity(dto);
    }
}
