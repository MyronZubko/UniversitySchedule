package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentRegistrationDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;

import java.util.List;

@Mapper(componentModel = "spring")
public interface StudentMapper {
    @Mapping(source = "group.groupName", target = "groupName")
    StudentViewDto toDto(Student student);

    @Mapping(source = "group.id", target = "groupId")
    StudentUpdateDto toStudentUpdateDto(Student student);
    List<StudentViewDto> toDtoList(List<Student> students);

    default Page<StudentViewDto> toDtoPage(Page<Student> page) {
        return page.map(this::toDto);
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "group", source = "group")
    Student toEntity(StudentFormDto dto, Group group);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "group", source = "group")
    Student toEntity(StudentRegistrationDto dto, Group group);

}
