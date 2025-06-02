package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;

public class DepartmentTestDataFactory {
    public static Department createDefaultDepartment() {
        return Department.builder()
                .departmentName("Computer Science")
                .build();
    }

    public static Department createDepartmentWithName(String name) {
        return Department.builder()
                .departmentName(name)
                .build();
    }
}
