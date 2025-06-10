package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomDto {
    private Long id;
    private Long roomNumber;
    private String roomName;
    private String roomDescription;
}
