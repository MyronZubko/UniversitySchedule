package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;

import java.util.Set;

public class StudentTestDataFactory {

        public static Student createDefaultStudent(Group defaultGroup, Role studentRole){
            return Student.builder()
                    .userName("student_" + System.nanoTime())
                    .password("password")
                    .roles(Set.of(studentRole))
                    .firstName("Ivan")
                    .lastName("Ivanenko")
                    .group(defaultGroup)
                    .courses(Set.of())
                    .build();
        }

        public static Student createStudentWithName(String firstName, String lastName,
                                                    Group defaultGroup, Role studentRole){
            return Student.builder()
                    .userName("student_" + firstName.toLowerCase() + "_" + System.nanoTime())
                    .password("password")
                    .roles(Set.of(studentRole))
                    .firstName(firstName)
                    .lastName(lastName)
                    .group(defaultGroup)
                    .courses(Set.of())
                    .build();
        }

    public static Student createStudentWithCourses(String firstName, String lastName,
                                                   Group defaultGroup, Role studentRole, Set<Course> courses) {
        return Student.builder()
                .userName("student_" + firstName.toLowerCase() + "_" + System.nanoTime())
                .password("password")
                .roles(Set.of(studentRole))
                .firstName(firstName)
                .lastName(lastName)
                .group(defaultGroup)
                .courses(courses)
                .build();
    }
}
