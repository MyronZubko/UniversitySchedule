package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CourseMapper {

    @Mapping(source = "department.id", target = "departmentId")
    @Mapping(source = "teacherInstructor", target = "teacherInstructor")
    CourseFormDto toFormDto(Course course);

    @Mapping(source = "department.id", target = "departmentId")
    @Mapping(source = "teacherInstructor", target = "teacherInstructorId", qualifiedByName = "teacherToId")
    CourseUpdateDto toUpdateDto(Course course);


    CourseViewDto toViewDto(Course course);

    @Named("teacherToId")
    default Long mapTeacherToId(Teacher teacher){
        return teacher.getId();
    }

    List<CourseViewDto> toDtoList(List<Course> courses);

    default Page<CourseViewDto> toDtoPage(Page<Course> page) {
        return page.map(this::toViewDto);
    }


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "teacherInstructor", ignore = true)
    Course toEntity(CourseFormDto dto, Department department);
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "teacherInstructor", ignore = true)
    Course updateDtoToEntity(CourseUpdateDto dto, Department department);
}
