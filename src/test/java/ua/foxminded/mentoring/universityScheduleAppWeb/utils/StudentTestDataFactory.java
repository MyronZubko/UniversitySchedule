package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import com.github.javafaker.Faker;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentRegistrationDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;

import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

public class StudentTestDataFactory {


    private static final Faker faker = new Faker();


    public static Student createDefaultStudent() {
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

    public static Student createRandomStudent(){
        Group group = GroupTestDataFactory.createDefaultGroup();
        Role studentRole = Role.builder()
                .id(1L)
                .name("STUDENT")
                .build();
        Set<Role> roles = Set.of(studentRole);

        return Student.builder()
                .id(faker.number().numberBetween(1L,100L))
                .userName(faker.letterify("?????###"))
                .firstName(faker.name().firstName())
                .lastName(faker.name().lastName())
                .group(group)
                .roles(roles)
                .build();
    }

    public static StudentFormDto createRandomStudentFormDto(){

        return StudentFormDto.builder()
                .withUserName(faker.letterify("?????###"))
                .withFirstName(faker.name().firstName())
                .withLastName(faker.name().lastName())
                .withGroupId(faker.number().numberBetween(1L,34L))
                .withPassword(faker.internet().password())
                .build();
    }

    public static StudentRegistrationDto createRandomStudentRegistrationDto(){
        String password = faker.internet().password();

        return StudentRegistrationDto.builder()
                .withUserName(faker.letterify("?????###"))
                .withFirstName(faker.name().firstName())
                .withLastName(faker.name().lastName())
                .withPassword(password)
                .withMatchingPassword(password)
                .build();
    }

    public static StudentUpdateDto createRandomStudentUpdateDto(){

        return StudentUpdateDto.builder()
                .withFirstName(faker.name().firstName())
                .withLastName(faker.name().lastName())
                .withGroupId(faker.number().numberBetween(1L,34L))
                .build();
    }

    public static StudentViewDto createRandomStudentViewDto(){

        return StudentViewDto.builder()
                .withId(faker.number().numberBetween(2L, 56L))
                .withFirstName(faker.name().firstName())
                .withLastName(faker.name().lastName())
                .withGroupName(faker.letterify("??-##"))
                .build();
    }

    public static Page<Student> createStudentPage(int count) {
        List<Student> students = IntStream.range(0, count)
                .mapToObj(i -> createRandomStudent())
                .toList();

        return new PageImpl<>(students);
    }
}
