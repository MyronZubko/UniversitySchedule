package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;

import java.time.LocalDate;
import java.time.LocalTime;

public class ScheduleTestDataFactory {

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

}
