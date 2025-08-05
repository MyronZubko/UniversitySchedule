package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import java.util.Set;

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

        public CourseViewDto build() {
            return new CourseViewDto(
                    id,
                    courseName,
                    courseDescription
            );
        }
    }
}
