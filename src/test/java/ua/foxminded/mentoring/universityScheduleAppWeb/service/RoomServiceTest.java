package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.RoomRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.RoomTestDataFactory;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;
    @Mock
    private AuditLogService auditLogService;
    @InjectMocks
    private RoomService roomService;
    private Room inputRoom;

    @BeforeEach
    void setUp() {
        inputRoom = RoomTestDataFactory.createDefaultRoom();
        inputRoom.setId(null);
    }

    @Test
    void findById_WhenFound_ShouldReturnRoom() {
        Long id = 5L;
        Room existing = Room.builder()
                .id(5L)
                .roomNumber(inputRoom.getRoomNumber())
                .roomName(inputRoom.getRoomName())
                .roomDescription(inputRoom.getRoomDescription())
                .build();

        when(roomRepository.findById(id)).thenReturn(Optional.of(existing));
        Room result = roomService.findById(id);
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals(1234L, result.getRoomNumber());
        assertEquals("Computer Science Room", result.getRoomName());
        assertEquals("Computer Science description", result.getRoomDescription());
        verify(roomRepository).findById(id);
        verifyNoMoreInteractions(roomRepository);
    }

    @Test
    void findById_WhenNotFound_ShouldThrowEntityNotFoundException() {
        Long id = 7L;
        when(roomRepository.findById(id)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> roomService.findById(id)
        );
        String expectedMessage = "Room with ID " + id + " not found";
        assertTrue(ex.getMessage().contains(expectedMessage),
                "Expected exception message to contain: " + expectedMessage + " but was: " + ex.getMessage() + "");

        verify(roomRepository).findById(id);
        verifyNoMoreInteractions(roomRepository);
    }

 /*   @Test
    void createRoom_ShouldReturnSavedRoom() {

        Room saved = Room.builder()
                .id(10L)
                .roomNumber(inputRoom.getRoomNumber())
                .roomName(inputRoom.getRoomName())
                .roomDescription(inputRoom.getRoomDescription())
                .build();

        when(roomRepository.save(any(Room.class))).thenReturn(saved);

        Room result = roomService.createRoom(inputRoom);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals(1234L, result.getRoomNumber());
        assertEquals("Computer Science Room", result.getRoomName());
        assertEquals("Computer Science description", result.getRoomDescription());

        verify(roomRepository, times(1)).save(any(Room.class));
        verifyNoMoreInteractions(roomRepository);
    }*/

 /*   @Test
    void createRoom_WhenRepositoryThrowsDataException_ShouldPropagateException() {

        when(roomRepository.save(any(Room.class)))
                .thenThrow(new DataIntegrityViolationException("Unique constraint violation"));

        DataIntegrityViolationException ex = assertThrows(
                DataIntegrityViolationException.class,
                () -> roomService.createRoom(inputRoom)
        );
        assertTrue(ex.getMessage().contains("Unique constraint violation"));
        verify(roomRepository, times(1)).save(any(Room.class));
        verifyNoMoreInteractions(roomRepository);
    }*/

/*    @Test
    void updateRoom_WhenFound_ShouldReturnUpdatedRoom() {

        Long id = 15L;
        Room existing = Room.builder()
                .id(15L)
                .roomNumber(inputRoom.getRoomNumber())
                .roomName(inputRoom.getRoomName())
                .roomDescription(inputRoom.getRoomDescription())
                .build();
        Room updatedData = Room.builder()
                .roomNumber(301L)
                .roomName("New Name")
                .roomDescription("New Description")
                .build();

        when(roomRepository.findById(id)).thenReturn(Optional.of(existing));

        Room result = roomService.updateRoom(id, updatedData);

        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals(301L, result.getRoomNumber());
        assertEquals("New Name", result.getRoomName());
        assertEquals("New Description", result.getRoomDescription());

        verify(roomRepository).findById(id);
        verifyNoMoreInteractions(roomRepository);
    }*/

    @Test
    void updateRoom_WhenNotFound_ShouldThrowEntityNotFoundException() {

        Long id = 20L;
        when(roomRepository.findById(id)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> roomService.updateRoom(id, inputRoom)
        );
        String expectedMessage = "Room with ID " + id + "not found";
        assertTrue(ex.getMessage().contains(expectedMessage),
                "Expected exception message to contain: " + expectedMessage + " but was: " + ex.getMessage() + " ");

        verify(roomRepository).findById(id);
        verifyNoMoreInteractions(roomRepository);
    }

    @Test
    void deleteRoom_ShouldDeleteRoom() {
        Long id = 25L;
        roomService.deleteRoom(id);
        verify(roomRepository, times(1)).deleteById(id);
        verifyNoMoreInteractions(roomRepository);
    }

    @Test
    void deleteRoom_WhenNotFound_ShouldThrowEntityNotFoundException() {

        Long id = 30L;
        doThrow(new EmptyResultDataAccessException(1)).when(roomRepository).deleteById(id);

        EntityNotFoundException ex = assertThrows(
                EntityNotFoundException.class,
                () -> roomService.deleteRoom(id)
        );
        String expectedMessage = "Room with ID " + id + " not found";
        assertTrue(ex.getMessage().contains(expectedMessage),
                "Expected exception message to contain: " + expectedMessage + " but was: " + ex.getMessage() + " ");

        verify(roomRepository).deleteById(id);
        verifyNoMoreInteractions(roomRepository);
    }

    @Test
    void deleteRoom_WhenDataIntegrityViolationException_ShouldPropagateException() {

        Long id = 35L;
        doThrow(new DataIntegrityViolationException("FK constraint")).when(roomRepository).deleteById(id);
        DataIntegrityViolationException ex = assertThrows(
                DataIntegrityViolationException.class,
                () -> roomService.deleteRoom(id)
        );
        assertTrue(ex.getMessage().contains("FK constraint"));
        verify(roomRepository).deleteById(id);
        verifyNoMoreInteractions(roomRepository);
    }


}
