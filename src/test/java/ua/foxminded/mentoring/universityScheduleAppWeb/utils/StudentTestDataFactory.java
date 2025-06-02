package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;

import java.util.Set;

public class StudentTestDataFactory {

        public static Student createDefaultStudent(){
            Role studentRole = Role.builder()
                    .name("STUDENT")
                    .build();
            Group defaultGroup = Group.builder()
                    .groupName("EE-12")
                    .build();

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

}
