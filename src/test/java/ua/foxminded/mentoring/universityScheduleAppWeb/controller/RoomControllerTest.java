package ua.foxminded.mentoring.universityScheduleAppWeb.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Room;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.RoomMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.RoomService;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.RoomTestDataFactory;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoomController.class)
public class RoomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoomService roomService;


    @Test
    void listRooms_ShouldReturnViewWithModelAttributes() throws Exception {

        RoomViewDto dto = RoomTestDataFactory.createRandomRoomViewDto();
        Page<RoomViewDto> page = new PageImpl<>(List.of(dto));

        when(roomService.findAllRoomDtos(any(Pageable.class))).thenReturn(page);


        mockMvc.perform(get("/rooms"))
                .andExpect(status().isOk())
                .andExpect(view().name("rooms"))
                .andExpect(model().attributeExists("rooms", "page"))
                .andExpect(model().attribute("rooms", contains(dto)));

        verify(roomService).findAllRoomDtos(any(Pageable.class));

    }
}
