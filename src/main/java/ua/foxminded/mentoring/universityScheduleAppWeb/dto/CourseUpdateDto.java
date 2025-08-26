package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import java.util.Set;

public record CourseUpdateDto(
        Long id,
        String courseName,
        String courseDescription,
        Long departmentId,
        Set<Long> teacherInstructorId


) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String courseName;
        private String courseDescription;
        private Long departmentId;
        private Set<Long> teacherInstructorId;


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

        public Builder withTeacherInstructorId(Set<Long> teacherInstructorId) {
            this.teacherInstructorId = teacherInstructorId;
            return this;
        }

        public CourseUpdateDto build() {
            return new CourseUpdateDto(
                    id,
                    courseName,
                    courseDescription,
                    departmentId,
                    teacherInstructorId
            );
        }
    }
}
