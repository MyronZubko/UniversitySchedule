package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;

import java.util.Set;

public class TeacherTestDataFactory {

    public static Teacher createDefaultTeacher(Department defaultDept, Role teacherRole) {
        return Teacher.builder()
                .userName("teacher_" + System.nanoTime())
                .password("password")
                .roles(Set.of(teacherRole))
                .firstName("Олексій")
                .lastName("Петренко")
                .department(defaultDept)
                .courses(Set.of())
                .build();
    }

    public static Teacher createTeacherWithCourses(Department defaultDept, Role teacherRole, Set<Course> courses) {
        return Teacher.builder()
                .userName("teacher_" + System.nanoTime())
                .password("password")
                .roles(Set.of(teacherRole))
                .firstName("Олексій")
                .lastName("Петренко")
                .department(defaultDept)
                .courses(courses)
                .build();
    }

    public static Teacher createAdvisorTeacher(String firstName, String lastName,
                                               Department defaultDept, Role teacherRole, Group group) {
        Teacher teacher = Teacher.builder()
                .userName("teacher_" + firstName.toLowerCase() + "_" + System.nanoTime())
                .password("password")
                .roles(Set.of(teacherRole))
                .firstName(firstName)
                .lastName(lastName)
                .department(defaultDept)
                .courses(Set.of())
                .build();

        group.setAcademicAdvisor(teacher);
        return teacher;
    }
}
