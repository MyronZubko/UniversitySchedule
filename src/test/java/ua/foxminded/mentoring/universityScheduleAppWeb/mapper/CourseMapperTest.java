package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.CourseTestDataFactory;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class CourseMapperTest {

    private static CourseMapper mapper;

    @BeforeAll
    static void setup() {
        mapper = Mappers.getMapper(CourseMapper.class);
    }

    @Test
    void toDto_WithValidCourse_ShouldMapFieldsCorrectly() {

        Course course = CourseTestDataFactory.createDefaultCourse();
        course.setId(123L);

        CourseViewDto dto = mapper.toViewDto(course);

        assertThat(dto).isNotNull();
        assertThat(dto.id()).isEqualTo(123L);
        assertThat(dto.courseName()).isEqualTo("Test Course");
        assertThat(dto.courseDescription()).isEqualTo("Default course description");
    }

    @Test
    void toDtoList_WithMultipleCourses_ShouldReturnListOfDtos() {

        Course c1 = CourseTestDataFactory.createDefaultCourse();
        c1.setId(1L);
        Course c2 = CourseTestDataFactory.createDefaultCourse();
        c2.setId(2L);
        List<Course> courses = Arrays.asList(c1, c2);

        List<CourseViewDto> dtos = mapper.toDtoList(courses);

        assertThat(dtos).hasSize(2);
        assertThat(dtos).extracting(CourseViewDto::id)
                .containsExactly(1L, 2L);
        assertThat(dtos).extracting(CourseViewDto::courseName)
                .allMatch(name -> name.equals("Test Course"));
    }

    @Test
    void toDtoList_WithEmptyList_ShouldReturnEmptyList() {
        List<CourseViewDto> dtos = mapper.toDtoList(Collections.emptyList());
        assertThat(dtos).isEmpty();
    }

    @Test
    void toDtoPage_WithPageOfCourses_ShouldReturnPageOfDtos() {

        Course c = CourseTestDataFactory.createDefaultCourse();
        c.setId(5L);
        Page<Course> page = new PageImpl<>(Collections.singletonList(c));

        Page<CourseViewDto> dtoPage = mapper.toDtoPage(page);

        assertThat(dtoPage).isNotNull();
        assertThat(dtoPage.getContent()).hasSize(1);
        CourseViewDto dto = dtoPage.getContent().get(0);
        assertThat(dto.id()).isEqualTo(5L);
        assertThat(dto.courseDescription()).isEqualTo("Default course description");
    }
}
