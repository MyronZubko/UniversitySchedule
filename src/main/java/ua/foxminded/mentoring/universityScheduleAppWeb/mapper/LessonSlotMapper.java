package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.LessonSlotFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.LessonSlotViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.LessonSlot;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.LessonSlotService;
@Mapper(componentModel = "spring")
public interface LessonSlotMapper {

    LessonSlotViewDto toViewDto (LessonSlot lessonSlot);

    LessonSlot toEntity(LessonSlotFormDto dto);

    default Page<LessonSlotViewDto> toViewDtoPage(Page<LessonSlot> page){
        return page.map(this::toViewDto);
    }
}
