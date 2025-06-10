package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class StudentMapperTest {

    private static StudentMapper mapper;

    @BeforeAll
    static void setup() {
        mapper = Mappers.getMapper(StudentMapper.class);
    }

    @Test
    void toDto_WithValidStudent_ShouldMapFieldsCorrectly() {
        Group group = Group.builder().id(7L).groupName("AA-11").build();
        Student student = Student.builder()
                .id(3L)
                .firstName("Taras")
                .lastName("Bilhii")
                .group(group)
                .build();
        StudentDto dto = mapper.toDto(student);
        assertThat(dto.getId()).isEqualTo(3L);
        assertThat(dto.getFirstName()).isEqualTo("Taras");
        assertThat(dto.getLastName()).isEqualTo("Bilhii");
        assertThat(dto.getGroupName()).isEqualTo("AA-11");
    }

    @Test
    void toDtoList_WithMultipleStudents_ShouldReturnListOfDtos() {
        Group g = Group.builder().groupName("BB-22").build();
        Student s1 = Student.builder().id(1L).firstName("Diana").lastName("Rutar").group(g).build();
        Student s2 = Student.builder().id(2L).firstName("Vasyl").lastName("Vynar").group(g).build();
        List<Student> students = Arrays.asList(s1, s2);
        List<StudentDto> dtos = mapper.toDtoList(students);
        assertThat(dtos).hasSize(2);
        assertThat(dtos).extracting(StudentDto::getId).containsExactly(1L, 2L);
        assertThat(dtos).extracting(StudentDto::getGroupName).allMatch(name -> name.equals("BB-22"));
    }

    @Test
    void toDtoList_WithEmptyList_ShouldReturnEmptyList() {
        List<StudentDto> dtos = mapper.toDtoList(Collections.emptyList());
        assertThat(dtos).isEmpty();
    }

    @Test
    void toDtoPage_WithPageOfStudents_ShouldReturnPageOfDtos() {
        Group g = Group.builder().groupName("CC-33").build();
        Student s = Student.builder().id(5L).firstName("Diana").lastName("Rutar").group(g).build();
        Page<Student> page = new PageImpl<>(Collections.singletonList(s));
        Page<StudentDto> dtoPage = mapper.toDtoPage(page);
        assertThat(dtoPage.getContent()).hasSize(1);
        StudentDto dto = dtoPage.getContent().get(0);
        assertThat(dto.getId()).isEqualTo(5L);
        assertThat(dto.getGroupName()).isEqualTo("CC-33");
    }
}
