package ua.foxminded.mentoring.universityScheduleAppWeb.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;

public interface RoomRepository extends JpaRepository<Room, Long> {

    boolean existsByRoomName(String roomName);

}
