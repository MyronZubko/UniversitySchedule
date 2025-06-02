package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

public class GroupTestDataFactory {
    public static Group createDefaultGroup() {
        return Group.builder()
                .groupName("Group A")
                .build();
    }

    public static Group createGroupWithAdvisor(String groupName,  Teacher advisor) {
        return Group.builder()
                .groupName(groupName)
                .academicAdvisor(advisor)
                .build();

    }
}
