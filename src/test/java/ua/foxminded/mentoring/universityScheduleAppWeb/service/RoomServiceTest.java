package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.RoomRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class RoomServiceTest {

    @Autowired
    private RoomService roomService;

    @Autowired
    private RoomRepository roomRepository;

    @BeforeEach
    void setUp() {
        roomRepository.deleteAll();
    }

    @Test
    void shouldCreateRoomSuccessfully() {
        Room room = new Room();
        room.setRoomNumber(101L);
        room.setRoomName("Lecture Hall");
        room.setRoomDescription("Large lecture hall on 1st floor");

        Room saved = roomService.createRoom(room);

        assertNotNull(saved.getId());
        assertEquals(101L, saved.getRoomNumber());
        assertEquals("Lecture Hall", saved.getRoomName());
        assertEquals("Large lecture hall on 1st floor", saved.getRoomDescription());
    }

    @Test
    void shouldThrowDataIntegrityViolationWhenCreatingWithoutRequiredFields() {
        Room room = new Room();

        assertThrows(DataIntegrityViolationException.class, () -> {
            roomService.createRoom(room);
        });
    }

    @Test
    void shouldFindRoomById() {
        Room room = new Room();
        room.setRoomNumber(202L);
        room.setRoomName("Seminar Room");
        room.setRoomDescription("Seminar room with projector");

        Room saved = roomService.createRoom(room);
        Room found = roomService.findById(saved.getId());

        assertEquals(saved.getRoomName(), found.getRoomName());
    }

    @Test
    void shouldThrowEntityNotFoundWhenFindByIdNotExist() {
        assertThrows(EntityNotFoundException.class, () -> {
            roomService.findById(999L);
        });
    }

    @Test
    void shouldFindAllRoomsPaged() {
        for (int i = 1; i <= 5; i++) {
            Room r = new Room();
            r.setRoomNumber((long) i);
            r.setRoomName("Room " + i);
            r.setRoomDescription("Description " + i);
            roomRepository.save(r);
        }

        Page<Room> page = roomService.findAllRooms(PageRequest.of(0, 3));
        assertEquals(3, page.getContent().size());
        assertEquals(5, page.getTotalElements());
        assertEquals(2, page.getTotalPages());
    }

    @Test
    void shouldUpdateRoomSuccessfully() {
        Room room = new Room();
        room.setRoomNumber(303L);
        room.setRoomName("Old Name");
        room.setRoomDescription("Old description");
        Room saved = roomService.createRoom(room);

        Room update = new Room();
        update.setRoomNumber(3031L);
        update.setRoomName("New Name");
        update.setRoomDescription("New description");

        Room updated = roomService.updateRoom(saved.getId(), update);

        assertEquals(3031L, updated.getRoomNumber());
        assertEquals("New Name", updated.getRoomName());
        assertEquals("New description", updated.getRoomDescription());
    }

    @Test
    void shouldThrowEntityNotFoundWhenUpdateNotExist() {
        Room update = new Room();
        update.setRoomNumber(1L);
        update.setRoomName("X");
        update.setRoomDescription("X");
        assertThrows(EntityNotFoundException.class, () -> {
            roomService.updateRoom(12345L, update);
        });
    }

    @Test
    void shouldThrowDataIntegrityViolationWhenUpdateWithInvalidData() {
        Room room = new Room();
        room.setRoomNumber(404L);
        room.setRoomName("Valid");
        room.setRoomDescription("Valid");
        Room saved = roomService.createRoom(room);

        Room invalid = new Room();
        invalid.setRoomNumber(null);
        invalid.setRoomName(null);
        invalid.setRoomDescription(null);

        assertThrows(DataIntegrityViolationException.class, () -> {
            roomService.updateRoom(saved.getId(), invalid);
        });
    }

    @Test
    void shouldDeleteRoomSuccessfully() {
        Room room = new Room();
        room.setRoomNumber(505L);
        room.setRoomName("ToDelete");
        room.setRoomDescription("Will be deleted");
        Room saved = roomService.createRoom(room);

        roomService.deleteRoom(saved.getId());

        assertFalse(roomRepository.existsById(saved.getId()));
    }

    @Test
    void shouldThrowEntityNotFoundWhenDeleteNotExist() {
        assertThrows(EntityNotFoundException.class, () -> {
            roomService.deleteRoom(888L);
        });
    }
}
