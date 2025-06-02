package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;

import java.util.Set;

public class TeacherTestDataFactory {



    public static Teacher createDefaultTeacher() {

        Role teacherRole = Role.builder()
                .name("TEACHER")
                .build();

        Department dept = Department.builder()
                .departmentName("Computer science")
                .build();

        return Teacher.builder()
                .userName("teacher_" + System.nanoTime())
                .roles(Set.of(teacherRole))
                .password("password")
                .firstName("Oleksii")
                .lastName("Petrenko")
                .department(dept)
                .courses(Set.of())
                .build();
    }


}
