package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentCreationDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;

import java.util.List;

@Mapper(componentModel = "spring")
public interface  StudentMapper {
    @Mapping(source = "group.groupName", target = "groupName")
    StudentDto toDto(Student student);

    List<StudentDto> toDtoList(List<Student> students);

    default Page<StudentDto> toDtoPage(Page<Student> page) {
        return page.map(this::toDto);
    }


    @Mapping(source = "group", target = "group")
    @Mapping(target = "id", ignore = true)
    Student toEntity(StudentCreationDto dto, Group group);


}
