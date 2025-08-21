package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;

import java.time.LocalDate;

@Mapper(componentModel = "spring")
public interface ScheduleMapper {

    default ScheduleViewDto toDto(Schedule schedule) {
        return new ScheduleViewDto(
                schedule.getId(),
                schedule.getLessonDate(),
                schedule.getLessonSlot() != null ? schedule.getLessonSlot().getId() : null,
                schedule.getCourse() != null ? schedule.getCourse().getId() : null,
                schedule.getGroup() != null ? schedule.getGroup().getId() : null,
                schedule.getTeacher() != null ? schedule.getTeacher().getId() : null,
                schedule.getRoom() != null ? schedule.getRoom().getId() : null
        );
    }


    default Schedule toEntity(ScheduleFormDto dto, LessonSlot lessonSlot, Course course,
                              Group group, Teacher teacher, Room room) {
        LocalDate lessonDate = dto.lessonDate();

        Schedule schedule = new Schedule();
        schedule.setLessonDate(lessonDate);
        schedule.setDayOfWeek(lessonDate.getDayOfWeek());
        schedule.setLessonSlot(lessonSlot);
        schedule.setCourse(course);
        schedule.setGroup(group);
        schedule.setTeacher(teacher);
        schedule.setRoom(room);
        return schedule;
    }

    default Page<ScheduleViewDto> toDtoPage(Page<Schedule> page){
        return page.map(this::toDto);
    }


}

