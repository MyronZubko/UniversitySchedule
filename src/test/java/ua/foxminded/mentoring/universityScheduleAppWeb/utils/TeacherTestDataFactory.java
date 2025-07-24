package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import com.github.javafaker.Faker;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;

import java.util.Set;
import java.util.stream.Collectors;

public class TeacherTestDataFactory {

    private static final Faker faker = new Faker();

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

    public static Teacher createFullTeacher() {

        Role teacherRole = Role.builder()
                .name("TEACHER")
                .build();

        Department dept = Department.builder()
                .departmentName("Computer science")
                .build();

        return Teacher.builder()
                .id(2L)
                .userName("teacher_" + System.nanoTime())
                .roles(Set.of(teacherRole))
                .password("password")
                .firstName("Oleksii")
                .lastName("Petrenko")
                .department(dept)
                .courses(Set.of())
                .build();
    }

    public static Teacher createRandomTeacherSetId(Long teacherId){

        return Teacher.builder()
                .id(teacherId)
                .userName(faker.letterify("?????###"))
                .firstName(faker.name().firstName())
                .lastName(faker.name().lastName())
                .department(DepartmentTestDataFactory.createFullDepartment())
                .roles(Set.of(RoleTestDataFactory.createTeacherRole()))
                .build();
    }

    public static Set<Teacher> createRandomSetTeachers (Set<Long> teacherInstructorId){
        return teacherInstructorId.stream()
                .map(id -> (createRandomTeacherSetId(id)))
                .collect(Collectors.toSet());

    }

}
