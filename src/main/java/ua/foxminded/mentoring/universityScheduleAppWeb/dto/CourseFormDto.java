package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

import java.util.List;
import java.util.Set;

public record CourseFormDto(
        Long id,
        String courseName,
        String courseDescription,
        Long departmentId,
        Set<Teacher> teacherInstructor


) {
}
