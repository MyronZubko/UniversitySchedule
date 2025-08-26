package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import com.github.javafaker.Faker;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

public class ScheduleTestDataFactory {

    private static final Faker faker = new Faker();
    public static Schedule createFullSchedule() {
        Department dept = Department.builder()
                .departmentName("Electrical Engineering Dept")
                .build();

        Course course = Course.builder()
                .courseName("Circuit Theory")
                .courseDescription("Analysis of electrical circuits")
                .department(dept)
                .build();

        Group group = Group.builder()
                .groupName("EE-12")
                .build();

        Room room = Room.builder()
                .roomName("EE Lab 12")
                .roomNumber(1236L)
                .roomDescription("Electrical Engineering Lab")
                .build();

        Teacher teacher = Teacher.builder()
                .userName("ee_professor")
                .password("eeSecure")
                .department(dept)
                .build();

        LessonSlot lessonSlot = LessonSlot.builder()
                .slotNumber(6L)
                .startTime(LocalTime.of(16, 0))
                .endTime(LocalTime.of(17, 45))
                .build();
        LocalDate localDate = LocalDate.of(2025, 12, 5);

        return Schedule.builder()
                .lessonDate(localDate)
                .dayOfWeek(localDate.getDayOfWeek())
                .lessonSlot(lessonSlot)
                .course(course)
                .group(group)
                .room(room)
                .teacher(teacher)
                .build();
    }

    public static ScheduleFormDto createRandomScheduleFormDto(){
        return ScheduleFormDto.builder()
                .withLessonDate(faker.date()
                        .future(10, java.util.concurrent.TimeUnit.DAYS)
                        .toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate())
                .withLessonSlotId(faker.number().numberBetween(1L, 5L))
                .withCourseId(faker.number().numberBetween(1L, 25L))
                .withGroupId(faker.number().numberBetween(1L, 15L))
                .withTeacherId(faker.number().numberBetween(1L, 25L))
                .withRoomId(faker.number().numberBetween(1L, 50L))
                .build();
    }

    public static ScheduleUpdateDto createRandomScheduleUpdateDto(){
        return ScheduleUpdateDto.builder()
                .withId(faker.number().numberBetween(1L, 100L))
                .withLessonDate(faker.date()
                        .future(10, java.util.concurrent.TimeUnit.DAYS)
                        .toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate())
                .withLessonSlotId(faker.number().numberBetween(1L, 5L))
                .withCourseId(faker.number().numberBetween(1L, 25L))
                .withGroupId(faker.number().numberBetween(1L, 15L))
                .withTeacherId(faker.number().numberBetween(1L, 25L))
                .withRoomId(faker.number().numberBetween(1L, 50L))
                .build();
    }

    public static ScheduleViewDto createRandomScheduleViewDto(){
        return ScheduleViewDto.builder()
                .withId(faker.number().numberBetween(1L, 100L))
                .withLessonDate(faker.date()
                        .future(10, java.util.concurrent.TimeUnit.DAYS)
                        .toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate())
                .withSlotNumber(faker.number().numberBetween(1L, 5L))
                .withCourseName(faker.educator().course())
                .withGroupName(faker.letterify("??-##"))
                .withTeacherName(faker.name().lastName())
                .withRoomNumber(faker.number().numberBetween(1L, 56L))
                .build();
    }
}
