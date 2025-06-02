package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;



public class CourseTestDataFactory {

    public static Course createDefaultCourse() {
        return Course.builder()
                .courseName("Test Course")
                .courseDescription("Default course description")
                .build();
    }

}
