package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.TeacherViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class TeacherMapperTest {

    private static TeacherMapper mapper;

    @BeforeAll
    static void setup() {
        mapper = Mappers.getMapper(TeacherMapper.class);
    }

    @Test
    void toDto_WithValidTeacher_ShouldMapFieldsCorrectly() {
        Department dept = Department.builder()
                .id(2L)
                .departmentName("Physics")
                .departmentDescription("Physics dept description")
                .build();
        Teacher teacher = Teacher.builder()
                .id(7L)
                .firstName("Jane")
                .lastName("Smith")
                .department(dept)
                .build();
        TeacherViewDto dto = mapper.toDto(teacher);
        assertThat(dto.id()).isEqualTo(7L);
        assertThat(dto.firstName()).isEqualTo("Jane");
        assertThat(dto.lastName()).isEqualTo("Smith");
        assertThat(dto.departmentName()).isEqualTo("Physics");
    }

    @Test
    void toDtoList_WithMultipleTeachers_ShouldReturnListOfDtos() {
        Department dept = Department.builder()
                .id(3L)
                .departmentName("Math")
                .departmentDescription("Math dept description")
                .build();
        Teacher t1 = Teacher.builder()
                .id(1L)
                .firstName("Alice")
                .lastName("Brown")
                .department(dept)
                .build();
        Teacher t2 = Teacher.builder()
                .id(2L)
                .firstName("Bob")
                .lastName("Green")
                .department(dept)
                .build();
        List<Teacher> teachers = Arrays.asList(t1, t2);
        List<TeacherViewDto> dtos = mapper.toDtoList(teachers);
        assertThat(dtos).hasSize(2);
        assertThat(dtos).extracting(TeacherViewDto::id).containsExactly(1L, 2L);
        assertThat(dtos).extracting(TeacherViewDto::departmentName)
                .allMatch(name -> name.equals("Math"));
    }

    @Test
    void toDtoList_WithEmptyList_ShouldReturnEmptyList() {
        List<TeacherViewDto> dtos = mapper.toDtoList(Collections.emptyList());
        assertThat(dtos).isEmpty();
    }

    @Test
    void toDtoPage_WithPageOfTeachers_ShouldReturnPageOfDtos() {
        Department dept = Department.builder()
                .id(4L)
                .departmentName("Chemistry")
                .departmentDescription("Chemistry dept description")
                .build();
        Teacher teacher = Teacher.builder()
                .id(5L)
                .firstName("Charlie")
                .lastName("Davis")
                .department(dept)
                .build();
        Page<Teacher> page = new PageImpl<>(Collections.singletonList(teacher));
        Page<TeacherViewDto> dtoPage = mapper.toDtoPage(page);
        assertThat(dtoPage.getContent()).hasSize(1);
        TeacherViewDto dto = dtoPage.getContent().get(0);
        assertThat(dto.id()).isEqualTo(5L);
        assertThat(dto.departmentName()).isEqualTo("Chemistry");
    }
}
