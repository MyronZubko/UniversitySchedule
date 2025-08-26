package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import java.util.Set;

public record CourseFormDto(
        Long id,
        String courseName,
        String courseDescription,
        Long departmentId,
        Set<TeacherViewDto> teacherInstructor


) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String courseName;
        private String courseDescription;
        private Long departmentId;
        private Set<TeacherViewDto> teacherInstructor;


        public Builder withId(Long id) {
            this.id = id;
            return this;
        }

        public Builder withCourseName(String courseName) {
            this.courseName = courseName;
            return this;
        }

        public Builder withCourseDescription(String courseDescription) {
            this.courseDescription = courseDescription;
            return this;
        }

        public Builder withDepartmentId(Long departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        public Builder withTeacherInstructor(Set<TeacherViewDto> teacherInstructor) {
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
