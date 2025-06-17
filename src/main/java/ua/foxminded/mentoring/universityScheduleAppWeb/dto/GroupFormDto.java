package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record GroupFormDto(
        String groupName,
        Long departmentId,
        Long teacherId

) {
}
