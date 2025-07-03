package ua.foxminded.mentoring.universityScheduleAppWeb.mapper;

import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.CourseUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.TeacherService;

import java.util.Set;
import java.util.stream.Collectors;
@Component
public class CourseManualMapper {

    private final TeacherService teacherService;

    public CourseManualMapper(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    public Course toEntityManual(CourseUpdateDto dto, Department department) {
        Course course = new Course();
        course.setId(dto.id());
        course.setCourseName(dto.courseName());
        course.setCourseDescription(dto.courseDescription());
        course.setDepartment(department);

        if (dto.teacherInstructorId() != null) {
            Set<Teacher> teachers = dto.teacherInstructorId().stream()
                    .map(teacherService::getReferenceById)
                    .collect(Collectors.toSet());
            course.setTeacherInstructor(teachers);
        }

        return course;
    }

    public Course toEntityManual(CourseFormDto dto, Department department) {
        Course course = new Course();
        course.setId(dto.id());
        course.setCourseName(dto.courseName());
        course.setCourseDescription(dto.courseDescription());
        course.setDepartment(department);

        if (dto.teacherInstructorId() != null) {
            Set<Teacher> teachers = dto.teacherInstructorId().stream()
                    .map(teacherService::getReferenceById)
                    .collect(Collectors.toSet());
            course.setTeacherInstructor(teachers);
        }

        return course;
    }
}
