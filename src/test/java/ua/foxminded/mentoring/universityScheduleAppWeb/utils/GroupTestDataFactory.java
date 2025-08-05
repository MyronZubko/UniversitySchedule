package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import com.github.javafaker.Faker;

import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

public class GroupTestDataFactory {

    private static final Faker faker = new Faker();
    public static Group createDefaultGroup() {
        return Group.builder()
                .groupName("ZZ-11")
                .academicAdvisor(Teacher.builder().id(1L).build())
                .department(Department.builder().id(2L).build())
                .build();
    }

    public static GroupUpdateDto randomGroupUpdateDto(){
        return GroupUpdateDto.builder()
                .id(faker.number().numberBetween(1L,100L))
                .groupName(faker.letterify("??-##"))
                .departmentId(faker.number().numberBetween(1L,20L))
                .build();
    }

    public static GroupFormDto randomGroupFormDto(){
        return GroupFormDto.builder()
                .groupName(faker.letterify("??-##"))
                .departmentId(faker.number().numberBetween(1L,20L))
                .teacherId(faker.number().numberBetween(1L,20L))
                .build();
    }

    public static GroupViewDto createRandomGroupViewDto(){
        return GroupViewDto.builder()
                .id(faker.number().numberBetween(1L,10L))
                .groupName(faker.letterify("??-##"))
                .departmentId(faker.number().numberBetween(1L,10L))
                .teacherId(faker.number().numberBetween(1L,10L))
                .build();
    }

}
