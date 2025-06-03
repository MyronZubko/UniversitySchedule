package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;

public class DepartmentTestDataFactory {
    public static Department createDefaultDepartment() {
        return Department.builder()
                .departmentName("Computer Science")
                .departmentDescription("Computer Science department description")
                .build();
    }


}
