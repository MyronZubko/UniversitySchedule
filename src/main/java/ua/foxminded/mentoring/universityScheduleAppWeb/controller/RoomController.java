package ua.foxminded.mentoring.universityScheduleAppWeb.controller;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.RoomViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.RoomMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.RoomService;


@Controller
public class RoomController {

    private final RoomService roomService;
    private final RoomMapper roomMapper;

    public RoomController(RoomService roomService, RoomMapper roomMapper) {
        this.roomService = roomService;
        this.roomMapper = roomMapper;
    }

    @GetMapping("/rooms")
    public String listRoom(
            @PageableDefault(size = 10, sort = "roomNumber") Pageable pageable,
            Model model) {
        Page<RoomViewDto> page = roomService.findAllRooms(pageable).map(roomMapper::toDto);

        model.addAttribute("rooms", page.getContent());
        model.addAttribute("page", page);

        return "rooms";
    }

}
