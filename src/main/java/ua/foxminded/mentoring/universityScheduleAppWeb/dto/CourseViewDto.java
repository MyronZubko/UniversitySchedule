package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record CourseViewDto(
        Long id,
        String courseName,
        String courseDescription

) {
    public static CourseViewDto.Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String courseName;
        private String courseDescription;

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

        public CourseViewDto build() {
            return new CourseViewDto(
                    id,
                    courseName,
                    courseDescription
            );
        }
    }
}
