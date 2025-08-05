package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import com.github.javafaker.Faker;
import org.testcontainers.shaded.org.checkerframework.checker.units.qual.C;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;

import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

public class CourseTestDataFactory {

    public static final Faker faker = new Faker();

    public static Course createDefaultCourse() {
        return Course.builder()
                .courseName("Test Course")
                .courseDescription("Default course description")
                .build();
    }

    public static Course createRandomCourse(){
        return Course.builder()
                .id(faker.number().numberBetween(1L,50L))
                .courseName(faker.educator().course())
                .courseDescription(faker.lorem().sentence(10))
                .teacherInstructor(TeacherTestDataFactory.createRandomSetTeachers(createRandomSetLong(3)))
                .department(DepartmentTestDataFactory.createDefaultDepartment())
                .build();
    }


    public static Set<Long> createRandomSetLong(int count){
        return new Random().longs(count, 1, 100)
                        .boxed()
                        .collect(Collectors.toSet());
    }



    public static CourseUpdateDto createRandomCourseUpdateDto(){
        Set<Long> teachersId = createRandomSetLong(3);

        return CourseUpdateDto.builder()
                .id(faker.number().numberBetween(1L,100L))
                .courseName(faker.educator().course())
                .courseDescription(faker.lorem().sentence(10))
                .departmentId(faker.number().numberBetween(1L, 10L))
                .teacherInstructorId(teachersId)
                .build();
    }

    public static CourseViewDto createRandomCourseViewDto(){

        return CourseViewDto.builder()
                .id(faker.number().numberBetween(1L,100L))
                .courseName(faker.educator().course())
                .courseDescription(faker.lorem().sentence(10))
                .build();
    }
}
