package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.RoomMapper;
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

    @Mock
    private RoomMapper roomMapper;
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
                "Expected exception message to contain: "
                        + expectedMessage + " but was: " + ex.getMessage() + "");

        verify(roomRepository).findById(id);
        verifyNoMoreInteractions(roomRepository);
    }

    @Test
    void createRoom_ShouldSavedRoom() {

        RoomFormDto dto = RoomTestDataFactory.createRandomRomeFormDto();
        Room room = Room.builder()
                .roomName(dto.roomName())
                .roomDescription(dto.roomDescription())
                .roomNumber(dto.roomNumber())
                .build();

        when(roomMapper.toEntity(dto)).thenReturn(room);
        when(roomRepository.save(any(Room.class))).thenReturn(room);
        roomService.createRoom(dto);

        ArgumentCaptor<Room> captor = ArgumentCaptor.forClass(Room.class);
        verify(roomRepository, times(1)).save(captor.capture());
        Room createdRoom = captor.getValue();

        assertNotNull(createdRoom);
        assertEquals(dto.roomNumber(), createdRoom.getRoomNumber());
        assertEquals(dto.roomName(), createdRoom.getRoomName());
        assertEquals(dto.roomDescription(), createdRoom.getRoomDescription());

        verify(roomRepository, times(1)).save(any(Room.class));
        verifyNoMoreInteractions(roomRepository);
    }

    @Test
    void createRoom_WhenRepositoryThrowsDataException_ShouldPropagateException() {

        RoomFormDto dto = RoomTestDataFactory.createRandomRomeFormDto();
        Room room = Room.builder()
                .roomName(dto.roomName())
                .roomDescription(dto.roomDescription())
                .roomNumber(dto.roomNumber())
                .build();

        when(roomMapper.toEntity(dto)).thenReturn(room);
        when(roomRepository.save(any(Room.class)))
                .thenThrow(new DataIntegrityViolationException("Unique constraint violation"));

        DataIntegrityViolationException ex = assertThrows(
                DataIntegrityViolationException.class,
                () -> roomService.createRoom(dto)
        );
        assertTrue(ex.getMessage().contains("Unique constraint violation"));
        verify(roomRepository, times(1)).save(any(Room.class));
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
