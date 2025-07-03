package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CourseMapper {
    CourseViewDto toDto(Course course);

    List<CourseViewDto> toDtoList(List<Course> courses);

    default Page<CourseViewDto> toDtoPage(Page<Course> page) {
        return page.map(this::toDto);
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "teacherInstructor", ignore = true)
    Course toEntity(CourseFormDto dto, Department department);
}
