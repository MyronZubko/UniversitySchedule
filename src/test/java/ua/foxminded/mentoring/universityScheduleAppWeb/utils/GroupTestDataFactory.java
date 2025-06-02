package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

public class GroupTestDataFactory {
    public static Group createDefaultGroup() {
        return Group.builder()
                .groupName("ZZ-11")
                .build();
    }

}
