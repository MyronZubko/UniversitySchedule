package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import com.github.javafaker.Faker;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;

public class DepartmentTestDataFactory {

    public static final Faker faker = new Faker();
    public static Department createDefaultDepartment() {
        return Department.builder()
                .departmentName("Computer Science")
                .departmentDescription("Computer Science department description")
                .build();
    }

    public static Department createFullDepartment() {
        return Department.builder()
                .id(1L)
                .departmentName("Computer Science")
                .departmentDescription("Computer Science department description")
                .build();
    }

    public static DepartmentViewDto createRandomDepartmentViewDto (){
        return DepartmentViewDto.builder()
                .id(faker.number().numberBetween(1L, 50L))
                .withDepartmentName(faker.educator().course() + "Department")
                .withDepartmentDescription(faker.lorem().sentence(10))
                .build();
    }

    public static DepartmentFormDto createRandomDepartmentFormDto (){
        return DepartmentFormDto.builder()
                .withDepartmentName(faker.educator().course() + "Department")
                .withDepartmentDescription(faker.lorem().sentence(10))
                .build();
    }


}
