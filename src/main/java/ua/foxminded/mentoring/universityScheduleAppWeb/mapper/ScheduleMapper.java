package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;

@Mapper(componentModel = "spring")
public interface ScheduleMapper {

    default ScheduleFormDto toDto(Schedule schedule) {
        return new ScheduleFormDto(
                schedule.getLessonDate(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getCourse() != null ? schedule.getCourse().getId() : null,
                schedule.getGroup() != null ? schedule.getGroup().getId() : null,
                schedule.getTeacher() != null ? schedule.getTeacher().getId() : null,
                schedule.getRoom() != null ? schedule.getRoom().getId() : null
        );
    }


    default Schedule toEntity(ScheduleFormDto dto, Course course, Group group, Teacher teacher, Room room) {
        Schedule schedule = new Schedule();
        schedule.setLessonDate(dto.lessonDate());
        schedule.setStartTime(dto.startTime());
        schedule.setEndTime(dto.endTime());
        schedule.setCourse(course);
        schedule.setGroup(group);
        schedule.setTeacher(teacher);
        schedule.setRoom(room);
        return schedule;
    }


}

