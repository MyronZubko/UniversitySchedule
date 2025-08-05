package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;

public class RoleTestDataFactory {
    public static Role createTeacherRole() {
        return Role.builder()
                .id(1L)
                .name("TEACHER")
                .build();

    }

    public static Role createStudentRole() {
        return Role.builder()
                .id(1L)
                .name("STUDENT")
                .build();

    }
}
