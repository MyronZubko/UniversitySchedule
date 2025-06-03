package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

public class GroupTestDataFactory {
    public static Group createDefaultGroup() {
        return Group.builder()
                .groupName("ZZ-11")
                .academicAdvisor(Teacher.builder().id(1L).build())
                .department(Department.builder().id(2L).build())
                .build();
    }

}
