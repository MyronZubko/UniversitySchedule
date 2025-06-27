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
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String courseName;
        private String courseDescription;
        private Long departmentId;
        private Set<Teacher> teacherInstructor;


        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder courseName(String courseName) {
            this.courseName = courseName;
            return this;
        }

        public Builder courseDescription(String courseDescription) {
            this.courseDescription = courseDescription;
            return this;
        }

        public Builder departmentId(Long departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        public Builder teacherInstructor(Set<Teacher> teacherInstructor) {
            this.teacherInstructor = teacherInstructor;
            return this;
        }

        public CourseFormDto build() {
            return new CourseFormDto(
                    id,
                    courseName,
                    courseDescription,
                    departmentId,
                    teacherInstructor
            );
        }
    }
}
